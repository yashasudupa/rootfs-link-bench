import React, { createContext, useContext, useState, useEffect } from 'react';

export interface FlagCountState {
  [assetId: string]: number;
}

interface FlagSyncContextType {
  flags: FlagCountState;
  flaggedByMe: Record<string, boolean>;
  totalFlags: number;
  flagDefect: (assetId: string) => void;
  unflagDefect: (assetId: string) => void;
  toggleFlag: (assetId: string) => void;
  getFlagCount: (assetId: string) => number;
  isFlaggedByMe: (assetId: string) => boolean;
}

const DEFAULT_FLAGS: FlagCountState = {
  POTHOLE: 14,
  GARBAGE_DUMP: 9,
  MANHOLE: 21,
  PATCH_WORK: 6,
};

const FlagSyncContext = createContext<FlagSyncContextType | undefined>(undefined);

export const FlagSyncProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [flags, setFlags] = useState<FlagCountState>(() => {
    try {
      const saved = localStorage.getItem('urbansetu_defect_flags');
      return saved ? JSON.parse(saved) : DEFAULT_FLAGS;
    } catch {
      return DEFAULT_FLAGS;
    }
  });

  const [flaggedByMe, setFlaggedByMe] = useState<Record<string, boolean>>(() => {
    try {
      const saved = localStorage.getItem('urbansetu_flagged_by_me');
      return saved ? JSON.parse(saved) : {};
    } catch {
      return {};
    }
  });

  useEffect(() => {
    localStorage.setItem('urbansetu_defect_flags', JSON.stringify(flags));
  }, [flags]);

  useEffect(() => {
    localStorage.setItem('urbansetu_flagged_by_me', JSON.stringify(flaggedByMe));
  }, [flaggedByMe]);

  const flagDefect = (assetId: string) => {
    if (flaggedByMe[assetId]) return;

    setFlags((prev) => {
      const updated = {
        ...prev,
        [assetId]: (prev[assetId] || 0) + 1,
      };
      return updated;
    });

    setFlaggedByMe((prev) => ({
      ...prev,
      [assetId]: true,
    }));

    // Dispatch event so other components / views react immediately
    window.dispatchEvent(
      new CustomEvent('urbansetu_flag_updated', {
        detail: { assetId, timestamp: Date.now() },
      })
    );
  };

  const unflagDefect = (assetId: string) => {
    if (!flaggedByMe[assetId]) return;

    setFlags((prev) => ({
      ...prev,
      [assetId]: Math.max(0, (prev[assetId] || 1) - 1),
    }));

    setFlaggedByMe((prev) => {
      const copy = { ...prev };
      delete copy[assetId];
      return copy;
    });

    window.dispatchEvent(
      new CustomEvent('urbansetu_flag_updated', {
        detail: { assetId, timestamp: Date.now() },
      })
    );
  };

  const toggleFlag = (assetId: string) => {
    if (flaggedByMe[assetId]) {
      unflagDefect(assetId);
    } else {
      flagDefect(assetId);
    }
  };

  const getFlagCount = (assetId: string): number => {
    return flags[assetId] || 0;
  };

  const isFlagged = (assetId: string): boolean => {
    return !!flaggedByMe[assetId];
  };

  const totalFlags = Object.values(flags).reduce((acc, count) => acc + count, 0);

  return (
    <FlagSyncContext.Provider
      value={{
        flags,
        flaggedByMe,
        totalFlags,
        flagDefect,
        unflagDefect,
        toggleFlag,
        getFlagCount,
        isFlaggedByMe: isFlagged,
      }}
    >
      {children}
    </FlagSyncContext.Provider>
  );
};

export const useFlagSync = () => {
  const context = useContext(FlagSyncContext);
  if (!context) {
    throw new Error('useFlagSync must be used within a FlagSyncProvider');
  }
  return context;
};
