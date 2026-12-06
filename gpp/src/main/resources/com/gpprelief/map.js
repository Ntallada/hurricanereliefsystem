var map = null;
var markers = [];
var routeLine = null;

function createMap() {
    if (map !== null) {
        return;
    }

    var mapEl = document.getElementById("map");
    if (!mapEl) {
        return;
    }

    map = L.map("map").setView([32.7765, -79.9311], 11);

    L.tileLayer(
        "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
        {
            maxZoom: 19,
            attribution: "&copy; OpenStreetMap contributors"
        }
    ).addTo(map);

    setTimeout(function () {
        if (map) {
            map.invalidateSize();
        }
    }, 150);
}

window.showLocations = function (locations) {
    createMap();
    if (!map) return;

    markers.forEach(function (marker) {
        marker.remove();
    });
    markers = [];

    if (!Array.isArray(locations) || locations.length === 0) {
        map.setView([32.7765, -79.9311], 11);
        return;
    }

    var bounds = L.latLngBounds();
    var validCount = 0;

    locations.forEach(function (location) {
        var lat = Number(location.latitude);
        var lng = Number(location.longitude);
        if (Number.isNaN(lat) || Number.isNaN(lng)) {
            return;
        }

        var position = [lat, lng];
        var label = location.name
            ? "<strong>" + location.name + "</strong><br>" + (location.address || "")
            : (location.address || "Shelter");

        var marker = L.marker(position)
            .addTo(map)
            .bindPopup(label);

        markers.push(marker);
        bounds.extend(position);
        validCount++;
    });

    if (validCount === 1) {
        map.setView(markers[0].getLatLng(), 14);
    } else if (validCount > 1) {
        map.fitBounds(bounds, { padding: [40, 40] });
    }
};

window.showRoute = function (routePoints) {
    createMap();
    if (!map) return;

    if (routeLine !== null) {
        routeLine.remove();
        routeLine = null;
    }

    if (!Array.isArray(routePoints) || routePoints.length < 2) {
        return;
    }

    routeLine = L.polyline(
        routePoints,
        {
            color: "blue",
            weight: 5
        }
    ).addTo(map);

    map.fitBounds(
        routeLine.getBounds(),
        { padding: [40, 40] }
    );
};

document.addEventListener("DOMContentLoaded", function () {
    createMap();
});