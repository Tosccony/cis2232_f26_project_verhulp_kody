/*
 Live Flights map. It starts with the planes from the search, asks our app for new positions every
 10 seconds, and in between moves each plane along its heading at its own speed.
 Uses the Leaflet map library (L) with OpenStreetMap's map.
*/
const UPDATE_SECONDS = 10;
const METRES_PER_NAUTICAL_MILE = 1852;

const box = document.getElementById('flight-map');
const statusText = document.getElementById('flight-map-status');
const airport = L.latLng(Number(box.dataset.lat), Number(box.dataset.lon));
const radius = box.dataset.distance * METRES_PER_NAUTICAL_MILE;
const planes = new Map(); //hex code -> the plane's marker, trail, path, speed and heading
let lastMoved = Date.now();

const map = L.map(box).fitBounds(airport.toBounds(radius * 2));
L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 18,
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
}).addTo(map);
L.circle(airport, {radius: radius, color: '#1B3A5C', weight: 1, fillOpacity: 0.04, interactive: false}).addTo(map);
L.circleMarker(airport, {radius: 5, color: '#D03B3B', fillOpacity: 1}).bindTooltip(box.dataset.city).addTo(map);

//textContent, never html: the flight's details come from outside our app
function popup(flight) {
    const content = document.createElement('div');
    const title = document.createElement('strong');
    title.textContent = flight.flight || 'Unknown flight';
    const description = document.createElement('div');
    description.textContent = flight.desc || flight.t || 'Unknown plane';
    content.append(title, description);
    if (!flight.hex.startsWith('~')) {
        const link = document.createElement('a');
        link.href = '/flights/' + encodeURIComponent(flight.hex) + '?' + box.dataset.query;
        link.textContent = 'View details';
        content.append(link);
    }
    return content;
}

function addPlane(flight, position) {
    const icon = L.divIcon({className: 'plane-icon', html: '<i class="fas fa-plane"></i>', iconSize: [24, 24]});
    const name = flight.flight || 'Unknown flight';
    const plane = {
        marker: L.marker(position, {icon: icon, title: name, alt: name}).bindPopup(popup(flight)).addTo(map),
        trail: L.polyline([], {color: '#1B3A5C', weight: 2, opacity: 0.5, interactive: false}).addTo(map),
        path: [],
        heading: 0
    };
    planes.set(flight.hex, plane);
    return plane;
}

//Put every plane where the api says it is, and take away the ones that have left
function update(flights) {
    const found = new Set();
    for (const flight of flights) {
        if (flight.lat == null || flight.lon == null) {
            continue;
        }
        found.add(flight.hex);
        const position = L.latLng(flight.lat, flight.lon);
        const plane = planes.get(flight.hex) || addPlane(flight, position);
        plane.speed = flight.gs ?? 0;
        plane.heading = flight.track ?? plane.heading;
        plane.path.push(position);
        plane.marker.setLatLng(position);
        //The icon points east, which is a heading of 90 degrees
        plane.marker.getElement().firstElementChild.style.transform = 'rotate(' + (plane.heading - 90) + 'deg)';
    }
    for (const [hex, plane] of planes) {
        if (!found.has(hex)) {
            plane.marker.remove();
            plane.trail.remove();
            planes.delete(hex);
        }
    }
}

//Between updates: distance = speed x time, along the heading. A nautical mile is 1/60 of a degree of latitude.
function move() {
    const now = Date.now();
    const hours = (now - lastMoved) / 3600000;
    lastMoved = now;
    if (document.hidden) {
        return;
    }
    for (const plane of planes.values()) {
        const from = plane.path.at(-1);
        const degrees = plane.speed * hours / 60;
        const angle = plane.heading * Math.PI / 180;
        const to = L.latLng(from.lat + degrees * Math.cos(angle),
            from.lng + degrees * Math.sin(angle) / Math.cos(from.lat * Math.PI / 180));
        if (plane.path.length === 1) {
            plane.path.push(to); //keep the first position as the start of the trail
        } else {
            plane.path[plane.path.length - 1] = to;
        }
        plane.marker.setLatLng(to);
        plane.trail.setLatLngs(plane.path);
    }
}

async function refresh() {
    if (document.hidden) {
        return;
    }
    try {
        const response = await fetch('/flights/data?' + box.dataset.query);
        if (!response.ok) {
            throw new Error('Response code ' + response.status);
        }
        update(await response.json());
        statusText.textContent = 'Updated at ' + new Date().toLocaleTimeString() + '.';
    } catch (e) {
        console.error(e);
        statusText.textContent = "Couldn't get new positions. Trying again.";
    }
}

update(JSON.parse(box.dataset.flights));
setInterval(move, 500);
setInterval(refresh, UPDATE_SECONDS * 1000);
