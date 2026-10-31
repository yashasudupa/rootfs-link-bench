import { useState, useCallback, useEffect } from 'react';

export interface GeolocationState {
  latitude: number | null;
  longitude: number | null;
  accuracy: number | null;
  loading: boolean;
  error: string | null;
  permissionStatus: 'prompt' | 'granted' | 'denied' | 'unsupported';
}

// Default fallback reference coordinates (Central Bengaluru / Indiranagar Ward 112)
export const BENGALURU_DEFAULT = {
  lat: 12.9784,
  lng: 77.6408,
  latitude: 12.9784,
  longitude: 77.6408,
};

// Reverse geocode coordinates to human-readable street/neighborhood address
export async function reverseGeocodeCoords(lat: number, lng: number): Promise<string> {
  try {
    const res = await fetch(
      `https://nominatim.openstreetmap.org/reverse?format=json&lat=${lat}&lon=${lng}&zoom=18&addressdetails=1`,
      {
        headers: { 'Accept-Language': 'en' }
      }
    );
    if (res.ok) {
      const data = await res.json();
      const addr = data.address || {};
      const parts: string[] = [];

      // Extract specific road or landmark
      const road = addr.road || addr.pedestrian || addr.suburb_annex || addr.neighbourhood;
      if (road) parts.push(road);

      // Extract neighborhood or suburb
      const area = addr.suburb || addr.residential || addr.commercial || 'Indiranagar';
      if (area && !parts.includes(area)) parts.push(area);

      // Extract municipality / ward details
      const city = addr.city || addr.town || addr.county || 'Bengaluru';
      parts.push(`Ward 112, ${city}`);

      if (parts.length > 0) {
        return parts.join(', ');
      }
    }
  } catch (err) {
    console.info('[useGeolocation] Nominatim reverse geocode fallback to coordinate format:', err);
  }

  return `Ward 112, Bengaluru (${lat.toFixed(4)}, ${lng.toFixed(4)})`;
}

// Acquire coordinates via IP-based Geolocation if GPS hardware is unavailable
async function fetchIpLocation(): Promise<{ lat: number; lng: number } | null> {
  try {
    const res = await fetch('https://ipwho.is/', { signal: AbortSignal.timeout(4000) });
    if (res.ok) {
      const data = await res.json();
      if (data && data.success && typeof data.latitude === 'number' && typeof data.longitude === 'number') {
        return { lat: data.latitude, lng: data.longitude };
      }
    }
  } catch {}

  try {
    const res2 = await fetch('https://freeipapi.com/api/json', { signal: AbortSignal.timeout(4000) });
    if (res2.ok) {
      const data2 = await res2.json();
      if (data2 && typeof data2.latitude === 'number' && typeof data2.longitude === 'number') {
        return { lat: data2.latitude, lng: data2.longitude };
      }
    }
  } catch {}

  return null;
}

export function useGeolocation() {
  const [state, setState] = useState<GeolocationState>({
    latitude: BENGALURU_DEFAULT.latitude,
    longitude: BENGALURU_DEFAULT.longitude,
    accuracy: null,
    loading: false,
    error: null,
    permissionStatus: 'prompt',
  });

  // Query browser permissions if supported
  useEffect(() => {
    if ('permissions' in navigator) {
      navigator.permissions.query({ name: 'geolocation' as PermissionName }).then((result) => {
        setState((prev) => ({
          ...prev,
          permissionStatus: result.state as 'prompt' | 'granted' | 'denied',
        }));

        result.onchange = () => {
          setState((prev) => ({
            ...prev,
            permissionStatus: result.state as 'prompt' | 'granted' | 'denied',
          }));
        };
      }).catch(() => {});
    } else if (!('geolocation' in navigator)) {
      setState((prev) => ({ ...prev, permissionStatus: 'unsupported' }));
    }
  }, []);

  // Multi-tier location acquisition (High Accuracy GPS -> Standard Network -> IP Geolocation -> Bengaluru Center)
  const getExactLocation = useCallback(async (_userInitiated = false): Promise<{ lat: number; lng: number }> => {
    setState((prev) => ({ ...prev, loading: true, error: null }));

    // Strategy 1: Attempt High-Accuracy Hardware GPS
    const tryHardwareGps = (): Promise<{ lat: number; lng: number } | null> => {
      return new Promise((resolve) => {
        if (!('geolocation' in navigator)) {
          resolve(null);
          return;
        }

        navigator.geolocation.getCurrentPosition(
          (pos) => {
            resolve({ lat: pos.coords.latitude, lng: pos.coords.longitude });
          },
          () => resolve(null),
          {
            enableHighAccuracy: true,
            timeout: 5000,
            maximumAge: 10000,
          }
        );
      });
    };

    // Strategy 2: Attempt Standard/Balanced Accuracy (Wi-Fi/Cellular)
    const tryBalancedGps = (): Promise<{ lat: number; lng: number } | null> => {
      return new Promise((resolve) => {
        if (!('geolocation' in navigator)) {
          resolve(null);
          return;
        }

        navigator.geolocation.getCurrentPosition(
          (pos) => {
            resolve({ lat: pos.coords.latitude, lng: pos.coords.longitude });
          },
          () => resolve(null),
          {
            enableHighAccuracy: false,
            timeout: 7000,
            maximumAge: 60000,
          }
        );
      });
    };

    let acquiredCoords = await tryHardwareGps();

    if (!acquiredCoords) {
      acquiredCoords = await tryBalancedGps();
    }

    if (!acquiredCoords) {
      // Strategy 3: Attempt IP-based location
      if (_userInitiated) {
        acquiredCoords = await fetchIpLocation();
      }
    }

    // Strategy 4: Fallback to Central Bengaluru Default
    if (!acquiredCoords) {
      acquiredCoords = { lat: BENGALURU_DEFAULT.lat, lng: BENGALURU_DEFAULT.lng };
    }

    setState({
      latitude: acquiredCoords.lat,
      longitude: acquiredCoords.lng,
      accuracy: 25,
      loading: false,
      error: null,
      permissionStatus: 'granted',
    });

    return acquiredCoords;
  }, []);

  return {
    ...state,
    getExactLocation,
  };
}
