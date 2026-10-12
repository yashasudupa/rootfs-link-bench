import React, { createContext, useContext, useState } from 'react';
import { UserProfile } from '../types';

interface UserProfileContextType {
  profile: UserProfile;
  updateProfile: (newName: string, newPhone: string, newEmail: string, newWard: string) => void;
}

const DEFAULT_PROFILE: UserProfile = {
  name: 'Kiran Kumar (Citizen)',
  phone: '+91 98450 78219',
  email: 'kiran.citizen@urbansetu.kar.nic.in',
  ward: 'Ward 112 - Indiranagar, Bengaluru',
  citizenId: 'CIT-BLR-kiran_citizen',
  karmaPoints: 135,
  tier: 'Silver Citizen',
  resolvedCount: 6,
  activeCount: 2,
  upvotesCount: 42,
};

const UserProfileContext = createContext<UserProfileContextType | undefined>(undefined);

export const UserProfileProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [profile, setProfile] = useState<UserProfile>(() => {
    const saved = localStorage.getItem('urbansetu_profile');
    if (saved) {
      try {
        const parsed = JSON.parse(saved);
        if (parsed.citizenId === 'CIT-BLR-kiran_citizen') return parsed;
      } catch {
        // fallback
      }
    }
    return DEFAULT_PROFILE;
  });

  const updateProfile = (newName: string, newPhone: string, newEmail: string, newWard: string) => {
    setProfile((prev) => {
      const updated = {
        ...prev,
        name: newName.trim() || prev.name,
        phone: newPhone.trim() || prev.phone,
        email: newEmail.trim() || prev.email,
        ward: newWard.trim() || prev.ward,
      };
      localStorage.setItem('urbansetu_profile', JSON.stringify(updated));
      return updated;
    });
  };

  return (
    <UserProfileContext.Provider value={{ profile, updateProfile }}>
      {children}
    </UserProfileContext.Provider>
  );
};

export const useUserProfile = () => {
  const context = useContext(UserProfileContext);
  if (!context) {
    throw new Error('useUserProfile must be used within a UserProfileProvider');
  }
  return context;
};
