import React, { useEffect, useRef } from 'react';
import L from 'leaflet';
import { CivicHazardPin, CivicIndexZone } from '../../types';

interface HomeMapProps {
  userLocation: { lat: number; lng: number };
  pins?: CivicHazardPin[];
  selectedPin?: CivicHazardPin | null;
  onSelectPin?: (pin: CivicHazardPin | null) => void;
  mapType?: 'roadmap' | 'satellite' | 'hybrid';
  zoom?: number;
  viewMode?: 'pins' | 'civic_index';
  zones?: CivicIndexZone[];
  selectedZone?: CivicIndexZone | null;
  onSelectZone?: (zone: CivicIndexZone | null) => void;
}

export const HomeMap: React.FC<HomeMapProps> = ({
  userLocation,
  pins = [],
  selectedPin = null,
  onSelectPin = () => {},
  mapType = 'roadmap',
  zoom = 15,
  viewMode = 'pins',
  zones = [],
  selectedZone = null,
  onSelectZone = () => {},
}) => {
  const mapContainerRef = useRef<HTMLDivElement>(null);
  const mapInstanceRef = useRef<L.Map | null>(null);
  const userMarkerRef = useRef<L.CircleMarker | null>(null);
  const userCircleRef = useRef<L.Circle | null>(null);
  const markersLayerRef = useRef<L.LayerGroup | null>(null);
  const zonesLayerRef = useRef<L.LayerGroup | null>(null);

  // Helper to re-render all pins cleanly
  const renderPins = (
    map: L.Map,
    pinList: CivicHazardPin[],
    selected: CivicHazardPin | null,
    mode: 'pins' | 'civic_index'
  ) => {
    if (!markersLayerRef.current) {
      markersLayerRef.current = L.layerGroup().addTo(map);
    }
    const layer = markersLayerRef.current;
    layer.clearLayers();

    pinList.forEach((pin) => {
      const isSelected = selected?.id === pin.id;
      const isHeatmapMode = mode === 'civic_index';

      const customIcon = L.divIcon({
        className: 'custom-hazard-pin',
        html: `
          <div style="
            background-color: ${pin.accentColor};
            width: ${isHeatmapMode ? '20px' : isSelected ? '32px' : '26px'};
            height: ${isHeatmapMode ? '20px' : isSelected ? '32px' : '26px'};
            border-radius: 50%;
            border: ${isHeatmapMode ? '1.5px solid white' : '2.5px solid white'};
            box-shadow: 0 4px 12px rgba(0,0,0,0.35);
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-size: ${isHeatmapMode ? '8px' : '11px'};
            font-weight: bold;
            cursor: pointer;
            opacity: ${isHeatmapMode ? '0.85' : '1'};
            transition: transform 0.2s ease;
            transform: ${isSelected ? 'scale(1.15)' : 'scale(1)'};
          ">
            ${
              isHeatmapMode
                ? '•'
                : pin.category === 'POTHOLES'
                ? '🕳️'
                : pin.category === 'LIGHTING'
                ? '💡'
                : pin.category === 'WATER'
                ? '💧'
                : '🗑️'
            }
          </div>
        `,
        iconSize: isHeatmapMode ? [20, 20] : [28, 28],
        iconAnchor: isHeatmapMode ? [10, 10] : [14, 14],
      });

      const marker = L.marker([pin.lat, pin.lng], { icon: customIcon });
      marker.on('click', () => {
        onSelectPin(pin);
      });
      marker.addTo(layer);
    });
  };

  // Helper to re-render Cumulative Civic Sense Index Zones
  const renderZones = (
    map: L.Map,
    zoneList: CivicIndexZone[],
    selected: CivicIndexZone | null,
    mode: 'pins' | 'civic_index'
  ) => {
    if (!zonesLayerRef.current) {
      zonesLayerRef.current = L.layerGroup().addTo(map);
    }
    const layer = zonesLayerRef.current;
    layer.clearLayers();

    if (mode !== 'civic_index') {
      return;
    }

    zoneList.forEach((zone) => {
      const isSelected = selected?.id === zone.id;

      // 1. Zonal colored circle area
      const circle = L.circle([zone.lat, zone.lng], {
        radius: zone.radius,
        color: zone.color,
        fillColor: zone.color,
        fillOpacity: isSelected ? 0.36 : 0.22,
        weight: isSelected ? 3.5 : 2,
        dashArray: zone.score < 50 ? '6, 6' : undefined,
      });

      circle.on('click', () => {
        onSelectZone(zone);
      });
      circle.addTo(layer);

      // 2. Interactive Civic Score Badge marker at center
      const badgeIcon = L.divIcon({
        className: 'custom-civic-zone-badge',
        html: `
          <div style="
            display: flex;
            align-items: center;
            gap: 6px;
            background: rgba(15, 23, 42, 0.94);
            color: white;
            padding: 4px 10px;
            border-radius: 9999px;
            border: 2px solid ${zone.color};
            box-shadow: 0 6px 18px rgba(0,0,0,0.4);
            font-family: ui-sans-serif, system-ui, sans-serif;
            font-size: 11px;
            font-weight: 700;
            white-space: nowrap;
            cursor: pointer;
            transform: translate(-50%, -50%) ${isSelected ? 'scale(1.15)' : 'scale(1)'};
            transition: transform 0.2s cubic-bezier(0.4, 0, 0.2, 1);
          ">
            <span style="
              width: 8px;
              height: 8px;
              border-radius: 50%;
              background: ${zone.color};
              box-shadow: 0 0 10px ${zone.color};
            "></span>
            <span style="color: #F8FAFC;">${zone.score}<span style="font-size: 9px; opacity: 0.65;">/100</span></span>
            <span style="font-size: 10px; opacity: 0.85; font-weight: 500; border-left: 1px solid rgba(255,255,255,0.25); padding-left: 6px;">${zone.name}</span>
          </div>
        `,
        iconSize: [0, 0],
        iconAnchor: [0, 0],
      });

      const badgeMarker = L.marker([zone.lat, zone.lng], { icon: badgeIcon });
      badgeMarker.on('click', () => {
        onSelectZone(zone);
      });
      badgeMarker.addTo(layer);
    });
  };

function getBengaluruWardLabel(lat: number, lng: number): { ward: string; area: string } {
  // Indiranagar 100ft Road Corridor (Ward 112)
  if (lat >= 12.968 && lat <= 12.990 && lng >= 77.630 && lng <= 77.655) {
    return { ward: 'Ward 112 (Domlur / Indiranagar)', area: 'Indiranagar 100ft Rd Corridor' };
  }
  // Central Bengaluru / Cubbon Park / Vidhana Soudha / Kasturba Rd (Ward 111 / 110)
  if (lat >= 12.960 && lat <= 12.985 && lng >= 77.585 && lng <= 77.615) {
    return { ward: 'Ward 111 (Shantala Nagar / Central)', area: 'Kasturba Rd • Cubbon Park' };
  }
  // Koramangala (Ward 151)
  if (lat >= 12.925 && lat <= 12.945 && lng >= 77.615 && lng <= 77.640) {
    return { ward: 'Ward 151 (Koramangala Valley)', area: '11th Main, Koramangala' };
  }
  // Jayanagar (Ward 168)
  if (lat >= 12.915 && lat <= 12.935 && lng >= 77.575 && lng <= 77.595) {
    return { ward: 'Ward 168 (Jayanagar Commercial)', area: 'Jayanagar 4th Block' };
  }
  // Bannerghatta / Arakere (Ward 193)
  if (lat >= 12.880 && lat <= 12.910 && lng >= 77.585 && lng <= 77.615) {
    return { ward: 'Ward 193 (Arakere Arterial)', area: 'Bannerghatta Main Road' };
  }
  return { ward: 'Bengaluru Municipal Ward', area: `${lat.toFixed(4)}° N, ${lng.toFixed(4)}° E` };
}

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
      const locInfo = getBengaluruWardLabel(loc.lat, loc.lng);
      userMarkerRef.current.setPopupContent(`<b>📍 Your Live GPS Location</b><br><span style="color:#0d9488;font-weight:700;">${locInfo.area}</span><br><span style="color:#64748b;font-size:10px;">${locInfo.ward}</span>`);
    } else {
      const marker = L.circleMarker([loc.lat, loc.lng], {
        radius: 8,
        color: '#ffffff',
        fillColor: '#0D9488',
        fillOpacity: 1,
        weight: 3,
      }).addTo(map);
      const locInfo = getBengaluruWardLabel(loc.lat, loc.lng);
      marker.bindPopup(`<b>📍 Your Live GPS Location</b><br><span style="color:#0d9488;font-weight:700;">${locInfo.area}</span><br><span style="color:#64748b;font-size:10px;">${locInfo.ward}</span>`);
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

    // Initial render of user location, pins, and zones
    updateUserLocation(map, userLocation);
    renderPins(map, pins, selectedPin, viewMode);
    renderZones(map, zones, selectedZone, viewMode);

    mapInstanceRef.current = map;

    // Observe size changes
    const ro = new ResizeObserver(() => {
      map.invalidateSize();
    });
    ro.observe(mapContainerRef.current);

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
      zonesLayerRef.current = null;
    };
  }, []);

  // Update on userLocation changes
  useEffect(() => {
    const map = mapInstanceRef.current;
    if (!map) return;
    updateUserLocation(map, userLocation);
    map.panTo([userLocation.lat, userLocation.lng], { animate: true });
  }, [userLocation]);

  // Update on pins, zones, selection or viewMode changes
  useEffect(() => {
    const map = mapInstanceRef.current;
    if (!map) return;
    renderPins(map, pins, selectedPin, viewMode);
    renderZones(map, zones, selectedZone, viewMode);
  }, [pins, selectedPin, zones, selectedZone, viewMode]);

  return (
    <div
      ref={mapContainerRef}
      className="w-full h-full select-none relative bg-slate-200"
      style={{ width: '100%', height: '100%', minHeight: '100%' }}
    />
  );
};

export default HomeMap;
