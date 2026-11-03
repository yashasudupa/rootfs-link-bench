import React, { createContext, useContext, useState } from 'react';
import { GrievanceRecord } from '../types';

interface GrievanceContextType {
  grievances: GrievanceRecord[];
  addGrievance: (category: string, location: string, description: string, photoUri?: string) => string;
  getLatestGrievance: () => GrievanceRecord | null;
  verifyGrievance: (id: string) => void;
}

const DEFAULT_GRIEVANCE: GrievanceRecord = {
  id: '#BBMP-8842',
  category: 'Pothole',
  location: '100ft Road, Indiranagar, Ward 112, Bengaluru',
  description: 'Deep hazardous road pothole near 12th Main junction, creating severe vehicle slowdown and tyre puncture hazard.',
  status: 'Ward Officer Review',
  reportedAt: '15m ago',
  estimatedCompletion: 'Within 24h',
  photoUri: '/pothole_evidence.jpg',
  logs: [
    {
      title: 'Submitted ➔ Citizen-Verified',
      subtitle: 'Ground photo corroboration attached to 3D Digital Twin',
      timestamp: 'Today, 11:15 AM',
      isPending: false,
      isCurrent: false,
    },
    {
      title: 'Ward Officer Triage',
      subtitle: 'In review with Municipal Ward Officer',
      timestamp: 'Today, 11:30 AM',
      isPending: false,
      isCurrent: true,
    },
    {
      title: 'AEE Budget Sanction',
      subtitle: 'Assistant Executive Engineer Sanction Pending',
      timestamp: '',
      isPending: true,
      isCurrent: false,
    },
    {
      title: 'Sub-Division Engineering Execution',
      subtitle: 'Sub-Division Engineering Department assigned for execution',
      timestamp: '',
      isPending: true,
      isCurrent: false,
    },
  ],
};

import { grievanceApi } from '../api/grievanceApi';

const GrievanceContext = createContext<GrievanceContextType | undefined>(undefined);

export const GrievanceProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [grievances, setGrievances] = useState<GrievanceRecord[]>(() => {
    const saved = localStorage.getItem('urbansetu_grievances');
    return saved ? JSON.parse(saved) : [DEFAULT_GRIEVANCE];
  });

    React.useEffect(() => {
    const handleDemoReset = () => {
      setGrievances([DEFAULT_GRIEVANCE]);
    };
    window.addEventListener('urbansetu_demo_reset', handleDemoReset);

    grievanceApi.getUserGrievances('kiran_citizen').then((liveItems) => {
      if (liveItems && Array.isArray(liveItems) && liveItems.length > 0) {
        const mapped: GrievanceRecord[] = liveItems.map((g: any) => {
          const status = g.status || 'Ward Officer Review';
          const categoryName = g.category === 'road_pothole' ? 'Pothole Hazard' :
                               g.category === 'streetlights' ? 'Defective Streetlight' :
                               g.category === 'pothole' ? 'Pothole Hazard' : g.category;
          return {
            id: g.grievance_id.startsWith('#') ? g.grievance_id : `#${g.grievance_id}`,
            category: categoryName,
            location: g.location || '100ft Road, Indiranagar, Ward 112, Bengaluru',
            description: g.description,
            status: status === 'SUBMITTED' ? 'Ward Officer Review' : status,
            reportedAt: '15m ago',
            estimatedCompletion: 'Within 24h',
            photoUri: g.evidence_path
              ? (g.evidence_path.includes('test_pothole_evidence') ? '/pothole_evidence.jpg' : g.evidence_path)
              : (g.category?.includes('pothole') || categoryName.includes('Pothole') ? '/pothole_evidence.jpg' : '/pre_annotated.png'),
            logs: [
              {
                title: 'Submitted ➔ Citizen-Verified',
                subtitle: 'Ground photo corroboration attached to 3D Digital Twin',
                timestamp: 'Today, 11:15 AM',
                isPending: false,
                isCurrent: false,
              },
              {
                title: 'Ward Officer Triage',
                subtitle: 'In review with Municipal Ward Officer',
                timestamp: 'Today, 11:30 AM',
                isPending: false,
                isCurrent: true,
              },
              {
                title: 'AEE Budget Sanction',
                subtitle: 'Assistant Executive Engineer Sanction Pending',
                timestamp: '',
                isPending: true,
                isCurrent: false,
              },
              {
                title: 'Sub-Division Engineering Execution',
                subtitle: 'Sub-Division Engineering Department assigned for execution',
                timestamp: '',
                isPending: true,
                isCurrent: false,
              },
            ],
          };
        });
        setGrievances(mapped);
        localStorage.setItem('urbansetu_grievances', JSON.stringify(mapped));
      }
    }).catch(() => {});

    return () => {
      window.removeEventListener('urbansetu_demo_reset', handleDemoReset);
    };
  }, []);

  const addGrievance = (
    category: string,
    location: string,
    description: string,
    photoUri?: string
  ): string => {
    const randomCase = Math.floor(1000 + Math.random() * 9000);
    const newId = `#BBMP-${randomCase}`;
    const now = new Date();
    const timeStr = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

    const newRecord: GrievanceRecord = {
      id: newId,
      category,
      location,
      description: description || 'Civic grievance reported via GPS map pin.',
      status: 'Ward Officer Review',
      reportedAt: 'Just now',
      estimatedCompletion: 'Within 24h',
      photoUri: photoUri || null,
      logs: [
        {
          title: 'Issue Resolved',
          subtitle: 'Awaiting contractor field work verification',
          timestamp: null,
          isPending: true,
          isCurrent: false,
        },
        {
          title: 'Assigned to Ward Engineer',
          subtitle: 'Routing to local municipal division',
          timestamp: 'PENDING',
          isPending: true,
          isCurrent: false,
        },
        {
          title: 'Report Submitted Successfully',
          subtitle: 'AI registered grievance with GPS verification',
          timestamp: `Today, ${timeStr}`,
          isPending: false,
          isCurrent: true,
        },
      ],
    };

    setGrievances((prev) => {
      const next = [newRecord, ...prev];
      localStorage.setItem('urbansetu_grievances', JSON.stringify(next));
      return next;
    });

    return newId;
  };

  const verifyGrievance = (id: string) => {
    setGrievances((prev) => {
      const next = prev.map((g) => {
        if (g.id === id) {
          return {
            ...g,
            status: 'CITIZEN VERIFIED',
            logs: [
              {
                title: 'Citizen Verified',
                subtitle: 'Resident confirmed resolution on-site (+20 Karma)',
                timestamp: 'Just now',
                isPending: false,
                isCurrent: true,
              },
              ...g.logs,
            ],
          };
        }
        return g;
      });
      localStorage.setItem('urbansetu_grievances', JSON.stringify(next));
      return next;
    });
  };

  const getLatestGrievance = () => grievances[0] || null;

  return (
    <GrievanceContext.Provider
      value={{
        grievances,
        addGrievance,
        getLatestGrievance,
        verifyGrievance,
      }}
    >
      {children}
    </GrievanceContext.Provider>
  );
};

export const useGrievances = () => {
  const context = useContext(GrievanceContext);
  if (!context) {
    throw new Error('useGrievances must be used within a GrievanceProvider');
  }
  return context;
};
