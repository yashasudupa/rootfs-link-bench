import React, { useEffect, useRef } from 'react';
import L from 'leaflet';
import { CivicHazardPin } from '../../types';

interface HomeMapProps {
  userLocation: { lat: number; lng: number };
  pins?: CivicHazardPin[];
  selectedPin?: CivicHazardPin | null;
  onSelectPin?: (pin: CivicHazardPin | null) => void;
  mapType?: 'roadmap' | 'satellite' | 'hybrid';
  zoom?: number;
}

export const HomeMap: React.FC<HomeMapProps> = ({
  userLocation,
  pins = [],
  selectedPin = null,
  onSelectPin = () => {},
  mapType = 'roadmap',
  zoom = 15,
}) => {
  const mapContainerRef = useRef<HTMLDivElement>(null);
  const mapInstanceRef = useRef<L.Map | null>(null);
  const userMarkerRef = useRef<L.CircleMarker | null>(null);
  const userCircleRef = useRef<L.Circle | null>(null);
  const markersLayerRef = useRef<L.LayerGroup | null>(null);

  // Helper to re-render all pins cleanly
  const renderPins = (map: L.Map, pinList: CivicHazardPin[], selected: CivicHazardPin | null) => {
    if (!markersLayerRef.current) {
      markersLayerRef.current = L.layerGroup().addTo(map);
    }
    const layer = markersLayerRef.current;
    layer.clearLayers();

    pinList.forEach((pin) => {
      const isSelected = selected?.id === pin.id;

      const customIcon = L.divIcon({
        className: 'custom-hazard-pin',
        html: `
          <div style="
            background-color: ${pin.accentColor};
            width: ${isSelected ? '32px' : '26px'};
            height: ${isSelected ? '32px' : '26px'};
            border-radius: 50%;
            border: 2.5px solid white;
            box-shadow: 0 4px 12px rgba(0,0,0,0.35);
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-size: 11px;
            font-weight: bold;
            cursor: pointer;
            transition: transform 0.2s ease;
            transform: ${isSelected ? 'scale(1.15)' : 'scale(1)'};
          ">
            ${
              pin.category === 'POTHOLES'
                ? '🕳️'
                : pin.category === 'LIGHTING'
                ? '💡'
                : pin.category === 'WATER'
                ? '💧'
                : '🗑️'
            }
          </div>
        `,
        iconSize: [28, 28],
        iconAnchor: [14, 14],
      });

      const marker = L.marker([pin.lat, pin.lng], { icon: customIcon });
      marker.on('click', () => {
        onSelectPin(pin);
      });
      marker.addTo(layer);
    });
  };

  // Helper to update user location marker
  const updateUserLocation = (map: L.Map, loc: { lat: number; lng: number }) => {
    if (userCircleRef.current) {
      userCircleRef.current.setLatLng([loc.lat, loc.lng]);
    } else {
      userCircleRef.current = L.circle([loc.lat, loc.lng], {
        radius: 65,
        color: '#0D9488',
        fillColor: '#0D9488',
        fillOpacity: 0.15,
        weight: 1.5,
      }).addTo(map);
    }

    if (userMarkerRef.current) {
      userMarkerRef.current.setLatLng([loc.lat, loc.lng]);
    } else {
      const marker = L.circleMarker([loc.lat, loc.lng], {
        radius: 8,
        color: '#ffffff',
        fillColor: '#0D9488',
        fillOpacity: 1,
        weight: 3,
      }).addTo(map);
      marker.bindPopup('<b>Your Live GPS Location</b><br>Ward 112, Indiranagar');
      userMarkerRef.current = marker;
    }
  };

  // Initialize Leaflet Map
  useEffect(() => {
    if (!mapContainerRef.current) return;

    // Clean up any existing instance or leftover leaflet id
    if (mapInstanceRef.current) {
      mapInstanceRef.current.remove();
      mapInstanceRef.current = null;
    }
    if ((mapContainerRef.current as any)._leaflet_id) {
      (mapContainerRef.current as any)._leaflet_id = null;
    }

    // Create map
    const map = L.map(mapContainerRef.current, {
      center: [userLocation.lat, userLocation.lng],
      zoom: zoom,
      zoomControl: false,
      attributionControl: false,
      fadeAnimation: true,
      zoomAnimation: true,
      scrollWheelZoom: false,
      touchZoom: false,
    });

    // Google Maps tiles (Roadmap 'm' or Satellite 's')
    const lyrsCode = mapType === 'satellite' ? 's' : 'm';
    const googleLayer = L.tileLayer(
      `https://mt{s}.google.com/vt/lyrs=${lyrsCode}&x={x}&y={y}&z={z}`,
      {
        maxZoom: 20,
        subdomains: ['0', '1', '2', '3'],
        attribution: '&copy; Google Maps',
      }
    );

    // Fallback OpenStreetMap tiles if Google tiles fail or throttle
    const osmFallback = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; OpenStreetMap',
    });

    googleLayer.on('tileerror', () => {
      if (!map.hasLayer(osmFallback)) {
        osmFallback.addTo(map);
      }
    });

    googleLayer.addTo(map);

    // Initial render of user location and pins
    updateUserLocation(map, userLocation);
    renderPins(map, pins, selectedPin);

    mapInstanceRef.current = map;

    // Observe size changes (e.g. animated screen entry, mobile container reflow)
    const ro = new ResizeObserver(() => {
      map.invalidateSize();
    });
    ro.observe(mapContainerRef.current);

    // Multiple invalidateSize ticks to handle transitions
    const t1 = setTimeout(() => map.invalidateSize(), 80);
    const t2 = setTimeout(() => map.invalidateSize(), 250);
    const t3 = setTimeout(() => map.invalidateSize(), 500);

    return () => {
      clearTimeout(t1);
      clearTimeout(t2);
      clearTimeout(t3);
      ro.disconnect();
      if (mapInstanceRef.current) {
        mapInstanceRef.current.remove();
        mapInstanceRef.current = null;
      }
      userCircleRef.current = null;
      userMarkerRef.current = null;
      markersLayerRef.current = null;
    };
  }, []);

  // Update on userLocation changes
  useEffect(() => {
    const map = mapInstanceRef.current;
    if (!map) return;
    updateUserLocation(map, userLocation);
    map.panTo([userLocation.lat, userLocation.lng], { animate: true });
  }, [userLocation]);

  // Update on pins or selection changes
  useEffect(() => {
    const map = mapInstanceRef.current;
    if (!map) return;
    renderPins(map, pins, selectedPin);
  }, [pins, selectedPin]);

  return (
    <div
      ref={mapContainerRef}
      className="w-full h-full select-none relative bg-slate-200"
      style={{ width: '100%', height: '100%', minHeight: '100%' }}
    />
  );
};

export default HomeMap;
