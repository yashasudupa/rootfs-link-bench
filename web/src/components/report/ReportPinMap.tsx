import React, { useEffect, useRef } from 'react';
import L from 'leaflet';
import { Crosshair } from 'lucide-react';

interface ReportPinMapProps {
  location: { lat: number; lng: number };
  onChangeLocation: (pos: { lat: number; lng: number }) => void;
  onUseGps: () => void;
  isLocating: boolean;
}

export const ReportPinMap: React.FC<ReportPinMapProps> = ({
  location,
  onChangeLocation,
  onUseGps,
  isLocating,
}) => {
  const mapContainerRef = useRef<HTMLDivElement>(null);
  const mapInstanceRef = useRef<L.Map | null>(null);
  const markerRef = useRef<L.Marker | null>(null);

  useEffect(() => {
    if (!mapContainerRef.current) return;

    if (mapInstanceRef.current) {
      mapInstanceRef.current.remove();
      mapInstanceRef.current = null;
    }
    if ((mapContainerRef.current as any)._leaflet_id) {
      (mapContainerRef.current as any)._leaflet_id = null;
    }

    const map = L.map(mapContainerRef.current, {
      center: [location.lat, location.lng],
      zoom: 16,
      zoomControl: false,
      attributionControl: false,
    });

    // Google Maps Roadmap Tiles
    L.tileLayer('https://mt{s}.google.com/vt/lyrs=m&x={x}&y={y}&z={z}', {
      maxZoom: 20,
      subdomains: ['0', '1', '2', '3'],
      attribution: '&copy; Google Maps',
    }).addTo(map);

    // Custom Draggable Civic Hazard Pin
    const pinIcon = L.divIcon({
      className: 'custom-hazard-pin',
      html: `
        <div style="
          width: 30px;
          height: 30px;
          background: #EF4444;
          border: 3px solid white;
          border-radius: 50%;
          box-shadow: 0 4px 12px rgba(0,0,0,0.4);
          display: flex;
          align-items: center;
          justify-content: center;
          color: white;
          font-size: 13px;
          cursor: grab;
        ">
          📍
        </div>
      `,
      iconSize: [30, 30],
      iconAnchor: [15, 15],
    });

    const marker = L.marker([location.lat, location.lng], {
      icon: pinIcon,
      draggable: true,
    }).addTo(map);

    marker.on('dragend', () => {
      const pos = marker.getLatLng();
      onChangeLocation({ lat: pos.lat, lng: pos.lng });
    });

    map.on('click', (e: L.LeafletMouseEvent) => {
      marker.setLatLng(e.latlng);
      onChangeLocation({ lat: e.latlng.lat, lng: e.latlng.lng });
    });

    markerRef.current = marker;
    mapInstanceRef.current = map;

    const ro = new ResizeObserver(() => {
      map.invalidateSize();
    });
    ro.observe(mapContainerRef.current);

    setTimeout(() => map.invalidateSize(), 100);
    setTimeout(() => map.invalidateSize(), 300);

    return () => {
      ro.disconnect();
      if (mapInstanceRef.current) {
        mapInstanceRef.current.remove();
        mapInstanceRef.current = null;
      }
      markerRef.current = null;
    };
  }, []);

  useEffect(() => {
    const map = mapInstanceRef.current;
    const marker = markerRef.current;
    if (!map || !marker) return;

    marker.setLatLng([location.lat, location.lng]);
    map.panTo([location.lat, location.lng], { animate: true });
  }, [location]);

  return (
    <div className="relative w-full h-[190px] rounded-2xl overflow-hidden border border-urbanBorder shadow-sm bg-slate-200">
      {/* Map Canvas */}
      <div ref={mapContainerRef} className="w-full h-full select-none" />

      {/* Google Maps Wordmark Logo (Bottom-Left) */}
      <div className="absolute left-2.5 bottom-2 z-20 pointer-events-none select-none">
        <span className="font-bold text-[11px] tracking-tight bg-white/90 backdrop-blur-xs px-1.5 py-0.5 rounded shadow-xs text-slate-700">
          <span className="text-[#4285F4]">G</span>
          <span className="text-[#EA4335]">o</span>
          <span className="text-[#FBBC05]">o</span>
          <span className="text-[#4285F4]">g</span>
          <span className="text-[#34A853]">l</span>
          <span className="text-[#EA4335]">e</span>
        </span>
      </div>

      {/* Floating GPS Button (Bottom-Right, matching Screenshot 4) */}
      <div className="absolute right-2.5 bottom-2 z-20">
        <button
          type="button"
          onClick={onUseGps}
          disabled={isLocating}
          className="px-2.5 py-1 rounded-full bg-urbanNavy/90 backdrop-blur-sm border border-slate-700 text-white text-[10px] font-bold flex items-center gap-1 shadow-md hover:bg-urbanNavy transition-all active:scale-95 disabled:opacity-50"
        >
          <Crosshair className={`w-3 h-3 text-urbanTeal ${isLocating ? 'animate-spin' : ''}`} />
          <span>{isLocating ? 'Acquiring...' : 'Use My GPS'}</span>
        </button>
      </div>
    </div>
  );
};

export default ReportPinMap;
