import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Building2,
  AlertTriangle,
  Clock,
  MapPin,
  CheckCircle2,
  ShieldAlert,
  ArrowRight,
  Filter,
  Wrench,
  Truck,
  Eye,
  FileCheck,
  Check,
  RotateCw,
  Search,
  ExternalLink,
  ArrowUpRight,
  X
} from 'lucide-react';
import { useFlagSync } from '../../context/FlagSyncContext';
import { CivicFloatingToast } from '../common/CivicFloatingToast';
import { useLanguage } from '../../context/LanguageContext';
import { getTechnicalTerm } from '../../utils/technicalTranslations';

interface TriageTicket {
  id: string;
  assetId: string;
  title: string;
  category: string;
  categoryLabel: string;
  severity: 'P1' | 'P2' | 'P3';
  severityColor: string;
  location: string;
  environmentalImpact?: string;
  ward: string;
  coordinates: string;
  slaRemaining: string;
  slaBreach: boolean;
  reporterName: string;
  reportedTime: string;
  photoUrl: string;
  assignedContractor: string;
  isCitizenVerified?: boolean;
  status: 'PENDING_TRIAGE' | 'WARD_OFFICER_REVIEW' | 'AEE_SANCTION_PENDING' | 'SUBDIVISION_EXECUTION' | 'WORK_ORDER_ISSUED' | 'CREW_DISPATCHED' | 'RESOLVED';
  statusLabel: string;
  workOrderNumber?: string;
  description: string;
  hierarchyStep?: number;
}

const INITIAL_TRIAGE_TICKETS: TriageTicket[] = [
  {
    id: '#MUN-PT-8842',
    assetId: 'POTHOLE',
    title: 'Waterlogged Carriageway Crater',
    category: 'POTHOLES',
    categoryLabel: 'Road Cavity Defect',
    severity: 'P1',
    severityColor: '#EF4444',
    location: '12th Main Road, Bannerghatta Arterial, Bengaluru',
    environmentalImpact: 'Causes deep water stagnation, mosquito breeding, and severe commuter two-wheeler skidding.',
    ward: 'Ward 193 (Arakere Arterial)',
    coordinates: '12.8984° N, 77.5996° E',
    slaRemaining: '3h 45m SLA remaining',
    slaBreach: false,
    reporterName: 'Arjun Kumar (Citizen ID #CK-8912)',
    reportedTime: 'Today, 09:15 AM',
    photoUrl: '/assets/civic_issues/pothole_waterlogged_ground.png',
    assignedContractor: 'Municipality Road Infrastructure Cell (Batch C)',
    isCitizenVerified: true,
    status: 'WARD_OFFICER_REVIEW',
    statusLabel: 'Citizen-Verified • Ward Officer Review Active',
    hierarchyStep: 2,
    description: 'Deep waterlogged cavity formed under elevated metro viaduct. Causes autos and two-wheelers to swerve into oncoming traffic.',
  },
  {
    id: '#MUN-SW-8839',
    assetId: 'GARBAGE_DUMP',
    title: 'Sidewalk Solid Waste Black-Spot',
    category: 'GARBAGE',
    categoryLabel: 'Solid Waste Hazard',
    severity: 'P1',
    severityColor: '#F97316',
    location: '12th Main Road, Jayanagar 4th Block, Bengaluru',
    environmentalImpact: 'Causes solid waste leachate soil contamination, pedestrian footpath blockage, and stray animal foraging.',
    ward: 'Ward 168 (Jayanagar Commercial)',
    coordinates: '12.9299° N, 77.5833° E',
    slaRemaining: '1h 15m (Urgent SLA)',
    slaBreach: false,
    reporterName: 'Sneha Rao (Verified Resident)',
    reportedTime: 'Today, 08:30 AM',
    photoUrl: '/assets/civic_issues/garbage_dump_ground.jpg',
    assignedContractor: 'Municipality Solid Waste Management (SWM Tipper Gang 4)',
    isCitizenVerified: true,
    status: 'AEE_SANCTION_PENDING',
    statusLabel: 'Escalated to AEE for Budget Sanction',
    hierarchyStep: 3,
    workOrderNumber: 'WO-4919',
    description: 'Debris and municipal solid waste obstructing pedestrian walkway. Creates health hazard and road constriction.',
  },
  {
    id: '#MUN-MH-8821',
    assetId: 'MANHOLE',
    title: 'Overflowing Sewer Chamber',
    category: 'DRAINAGE',
    categoryLabel: 'Underground Sewerage',
    severity: 'P1',
    severityColor: '#DC2626',
    location: '11th Main Road, Koramangala 4th Block, Bengaluru',
    environmentalImpact: 'Raw sewage overflow onto carriageway, toxic odor dispersion, and severe waterborne infection hazard.',
    ward: 'Ward 151 (Koramangala Valley)',
    coordinates: '12.9344° N, 77.6271° E',
    slaRemaining: 'Breach Warning (< 45m)',
    slaBreach: true,
    reporterName: 'Karthik V (Citizen Sensor)',
    reportedTime: 'Yesterday, 04:10 PM',
    photoUrl: '/assets/civic_issues/manhole_overflow_ground.jpg',
    assignedContractor: 'BWSSB Underground Drainage Division',
    isCitizenVerified: true,
    status: 'SUBDIVISION_EXECUTION',
    statusLabel: 'Forwarded to Sub-Division Engineering for Execution',
    hierarchyStep: 4,
    workOrderNumber: 'BWSSB-WO-1082',
    description: 'Cast-iron inspection chamber protruding +2.5cm above road surface with stagnant runoff backflow along carriageway.',
  },
  {
    id: '#MUN-RD-8804',
    assetId: 'PATCH_WORK',
    title: 'Road Cavity & Surface Depression',
    category: 'ROADWORK',
    categoryLabel: 'Asphalt Deterioration',
    severity: 'P2',
    severityColor: '#EAB308',
    location: '80ft Road, 6th Block Koramangala, Bengaluru',
    environmentalImpact: 'Asphalt stripping, sub-grade gravel displacement, and high-impact vehicular axle fatigue.',
    ward: 'Ward 151 (Koramangala Central)',
    coordinates: '12.9351° N, 77.6265° E',
    slaRemaining: '18h SLA remaining',
    slaBreach: false,
    reporterName: 'M. Suresh (Commuter)',
    reportedTime: 'Yesterday, 06:45 PM',
    photoUrl: '/assets/civic_issues/pothole_cavity_closeup.jpg',
    assignedContractor: 'Municipality Cold-Mix Rapid Patch Gang',
    isCitizenVerified: false,
    status: 'PENDING_TRIAGE',
    statusLabel: 'AI-Detected • Awaiting Municipal Triage',
    hierarchyStep: 1,
    description: 'Sub-base aggregate erosion with edge fracturing. Cavity widening after recent precipitation.',
  },
];

export const MunicipalGrievanceTriage: React.FC = () => {
  const { language } = useLanguage();
  const navigate = useNavigate();
  const { totalFlags, getFlagCount } = useFlagSync();

  const [tickets, setTickets] = useState<TriageTicket[]>(() => {
    try {
      const stored = localStorage.getItem('urbansetu_survey_issues');
      if (stored) {
        const issues = JSON.parse(stored);
        const mappedSurveyTickets: TriageTicket[] = issues.map((iss: any) => ({
          id: iss.id.startsWith('#') ? iss.id : `#${iss.id}`,
          assetId: iss.assetId,
          title: iss.title,
          category: iss.category ? iss.category.toUpperCase() : 'CIVIC_DEFECT',
          categoryLabel: iss.categoryLabel || 'Citizen Survey Verified',
          severity: 'P1',
          severityColor: '#EF4444',
          location: iss.locationName || 'Bengaluru Ward Sector',
          environmentalImpact: iss.environmentalImpact || 'Causes commuter traffic slowdown and roadway hazard.',
          ward: iss.ward || 'Ward 193',
          coordinates: iss.coordinates || '12.8984° N, 77.5996° E',
          slaRemaining: '4h 00m (High Priority SLA)',
          slaBreach: false,
          reporterName: 'Citizen Verifier (Via Survey Window)',
          reportedTime: iss.timestamp || 'Just now',
          photoUrl: iss.imageSrc,
          assignedContractor: 'Municipality Rapid Response Cell',
          isCitizenVerified: true,
          status: (iss.hierarchyLevel as any) || (iss.status === 'AEE_SANCTION_PENDING' ? 'AEE_SANCTION_PENDING' : iss.status === 'SUBDIVISION_EXECUTION' ? 'SUBDIVISION_EXECUTION' : iss.status === 'RESOLVED' ? 'RESOLVED' : 'WARD_OFFICER_REVIEW'),
          hierarchyStep: iss.hierarchyStep || (iss.status === 'RESOLVED' ? 5 : iss.status === 'SUBDIVISION_EXECUTION' ? 4 : iss.status === 'AEE_SANCTION_PENDING' ? 3 : iss.status === 'WARD_OFFICER_REVIEW' ? 2 : 1),
          statusLabel: iss.statusLabel || 'Citizen-Verified • In Review with Municipal Ward Officer',
          description: iss.description || iss.notes || 'Verified ground defect with corroborating evidence.',
        }));

        // Merge mapped survey tickets at the top
        return [...mappedSurveyTickets, ...INITIAL_TRIAGE_TICKETS];
      }
    } catch {}
    return INITIAL_TRIAGE_TICKETS;
  });

  const [filter, setFilter] = useState<'ALL' | 'CITIZEN_VERIFIED' | 'P1' | 'PENDING' | 'EXECUTING' | 'DISPATCHED'>('ALL');
  const [toastMessage, setToastMessage] = useState<string | null>(null);
  const [inspectingTicket, setInspectingTicket] = useState<TriageTicket | null>(null);

  // Listen for live survey issue logging
  React.useEffect(() => {
    const handleNewSurvey = (e: any) => {
      const iss = e.detail;
      if (!iss) return;
      const newTicket: TriageTicket = {
        id: iss.id.startsWith('#') ? iss.id : `#${iss.id}`,
        assetId: iss.assetId,
        title: iss.title,
        category: iss.category ? iss.category.toUpperCase() : 'CIVIC_DEFECT',
        categoryLabel: 'Citizen Survey Verified',
        severity: 'P1',
        severityColor: '#EF4444',
        location: iss.locationName,
        environmentalImpact: iss.environmentalImpact,
        ward: iss.ward,
        coordinates: iss.coordinates,
        slaRemaining: '4h 00m (High Priority SLA)',
        slaBreach: false,
        reporterName: 'Citizen Verifier (Via Survey Window)',
        reportedTime: iss.timestamp || 'Just now',
        photoUrl: iss.imageSrc,
        assignedContractor: 'Municipality Rapid Response Cell',
        isCitizenVerified: true,
        status: 'WARD_OFFICER_REVIEW',
        statusLabel: 'Citizen-Verified • Ward Officer Review Active',
        description: iss.description || iss.notes,
      };
      setTickets((prev) => [newTicket, ...prev.filter((t) => t.id !== newTicket.id)]);
      setToastMessage(`⚡ New Citizen-Verified Asset ${newTicket.id} received in Triage! Priority P1`);
      setTimeout(() => setToastMessage(null), 5000);
    };

    window.addEventListener('urbansetu_survey_issue_logged', handleNewSurvey);
    return () => window.removeEventListener('urbansetu_survey_issue_logged', handleNewSurvey);
  }, []);

  // Broadcast hierarchy state changes to sync user tracking page
  const broadcastEscalation = (ticket: TriageTicket, nextStatus: string, nextStatusLabel: string, step: number) => {
    try {
      const stored = localStorage.getItem('urbansetu_survey_issues');
      if (stored) {
        const issues = JSON.parse(stored);
        const cleanTargetId = (ticket.id || '').replace(/^#/, '').trim();
        const updated = issues.map((iss: any) => {
          const cleanIssId = (iss.id || '').replace(/^#/, '').trim();
          const titleMatch = iss.title && ticket.title && iss.title.toLowerCase() === ticket.title.toLowerCase();
          if (cleanIssId === cleanTargetId || (iss.assetId && iss.assetId === ticket.assetId) || titleMatch) {
            return {
              ...iss,
              status: nextStatus,
              hierarchyLevel: nextStatus,
              hierarchyStep: step,
              statusLabel: nextStatusLabel,
            };
          }
          return iss;
        });
        localStorage.setItem('urbansetu_survey_issues', JSON.stringify(updated));
      }

      // Also sync to standard grievances if matched
      const storedGrv = localStorage.getItem('urbansetu_grievances');
      if (storedGrv) {
        const grvs = JSON.parse(storedGrv);
        const cleanTargetId = (ticket.id || '').replace(/^#/, '').trim();
        const updatedGrvs = grvs.map((g: any) => {
          const cleanGId = (g.id || '').replace(/^#/, '').trim();
          const titleMatch = g.category && ticket.title && g.category.toLowerCase().includes(ticket.category.toLowerCase());
          if (cleanGId === cleanTargetId || titleMatch) {
            return {
              ...g,
              status: step >= 5 ? 'RESOLVED' : step >= 4 ? 'IN EXECUTION' : step >= 3 ? 'AEE SANCTION PENDING' : 'WARD OFFICER REVIEW',
              hierarchyStep: step,
            };
          }
          return g;
        });
        localStorage.setItem('urbansetu_grievances', JSON.stringify(updatedGrvs));
      }
    } catch {}

    window.dispatchEvent(
      new CustomEvent('urbansetu_issue_escalated', {
        detail: {
          ticketId: ticket.id,
          assetId: ticket.assetId,
          status: nextStatus,
          statusLabel: nextStatusLabel,
          step,
        },
      })
    );
  };

  // Inspect ticket & advance to Step 2: Ward Officer Triage if pending
  const handleInspectTicket = (ticket: TriageTicket) => {
    let updated = { ...ticket };
    const currentStep = ticket.hierarchyStep || 1;
    if (currentStep <= 1 || ticket.status === 'PENDING_TRIAGE' || (ticket.isCitizenVerified && currentStep <= 1)) {
      updated = {
        ...ticket,
        status: 'WARD_OFFICER_REVIEW',
        statusLabel: 'Citizen-Verified • In Review with Municipal Ward Officer',
        hierarchyStep: 2,
      };
      setTickets((prev) => prev.map((t) => (t.id === ticket.id ? updated : t)));
      broadcastEscalation(
        updated,
        'WARD_OFFICER_REVIEW',
        'Citizen-Verified • In Review with Municipal Ward Officer',
        2
      );
      setToastMessage(`🔍 Ward Officer Triage active for ${ticket.id}. User tracking timeline updated!`);
      setTimeout(() => setToastMessage(null), 3500);
    }
    setInspectingTicket(updated);
  };

  // Hierarchy Step 1 -> 2: Ward Officer forwards to AEE for budget sanction
  const handleForwardToAEE = (ticketId: string) => {
    const targetTicket = tickets.find((t) => t.id === ticketId);
    if (!targetTicket) return;

    const updatedTicket: TriageTicket = {
      ...targetTicket,
      status: 'AEE_SANCTION_PENDING',
      statusLabel: 'Forwarded to Assistant Executive Engineer (AEE) for Budget Sanction',
      hierarchyStep: 3,
    };

    setTickets((prev) => prev.map((t) => (t.id === ticketId ? updatedTicket : t)));
    if (inspectingTicket && inspectingTicket.id === ticketId) {
      setInspectingTicket(updatedTicket);
    }
    broadcastEscalation(
      updatedTicket,
      'AEE_SANCTION_PENDING',
      'Forwarded to Assistant Executive Engineer (AEE) for Budget Sanction',
      3
    );
    setToastMessage(`✅ Escalated ${ticketId} to AEE for budget sanction. Live tracker updated!`);
    setTimeout(() => setToastMessage(null), 4000);
  };

  // Hierarchy Step 2 -> 3: AEE sanctions budget and forwards to Sub-Division Engineering for Execution
  const handleForwardToSubdivision = (ticketId: string) => {
    const targetTicket = tickets.find((t) => t.id === ticketId);
    if (!targetTicket) return;

    const wo = `MUN-WO-${Math.floor(2000 + Math.random() * 8000)}`;
    const updatedTicket: TriageTicket = {
      ...targetTicket,
      status: 'SUBDIVISION_EXECUTION',
      statusLabel: 'Forwarded to Sub-Division Engineering Department for Execution',
      workOrderNumber: wo,
      hierarchyStep: 4,
    };

    setTickets((prev) => prev.map((t) => (t.id === ticketId ? updatedTicket : t)));
    if (inspectingTicket && inspectingTicket.id === ticketId) {
      setInspectingTicket(updatedTicket);
    }
    broadcastEscalation(
      updatedTicket,
      'SUBDIVISION_EXECUTION',
      'Forwarded to Sub-Division Engineering Department for Execution',
      4
    );
    setToastMessage(`🚀 Sanction approved! Work order #${wo} forwarded to Sub-Division Engineering.`);
    setTimeout(() => setToastMessage(null), 4000);
  };

  // Hierarchy Step 3 -> 4: Sub-Division marks remediated & closes loop
  const handleMarkResolved = (ticketId: string) => {
    const targetTicket = tickets.find((t) => t.id === ticketId);
    if (!targetTicket) return;

    const updatedTicket: TriageTicket = {
      ...targetTicket,
      status: 'RESOLVED',
      statusLabel: 'Remediation Executed & Verified by Municipality Staff',
      hierarchyStep: 5,
    };

    setTickets((prev) => prev.map((t) => (t.id === ticketId ? updatedTicket : t)));
    if (inspectingTicket && inspectingTicket.id === ticketId) {
      setInspectingTicket(updatedTicket);
    }
    broadcastEscalation(
      updatedTicket,
      'RESOLVED',
      'Remediation Executed & Verified by Municipality Staff',
      5
    );

    // Award +30 Karma points upon successful civic resolution & administrative closure
    try {
      const currentBalance = parseInt(localStorage.getItem('urbansetu_karma_balance') || '135', 10);
      const nextBalance = currentBalance + 30;
      localStorage.setItem('urbansetu_karma_balance', nextBalance.toString());
      window.dispatchEvent(new CustomEvent('urbansetu_karma_earned', { detail: { points: 30, ticketId } }));
      window.dispatchEvent(new CustomEvent('storage'));
    } catch {}

    setToastMessage(`Ticket ${ticketId} remediation verified & closed. +30 Karma credited to citizen.`);
    setTimeout(() => setToastMessage(null), 4000);
  };

  const filteredTickets = tickets.filter((t) => {
    if (filter === 'CITIZEN_VERIFIED') return t.isCitizenVerified;
    if (filter === 'P1') return t.severity === 'P1';
    if (filter === 'PENDING') return t.status === 'PENDING_TRIAGE' || t.status === 'WARD_OFFICER_REVIEW';
    if (filter === 'EXECUTING') return t.status === 'AEE_SANCTION_PENDING' || t.status === 'SUBDIVISION_EXECUTION' || t.status === 'WORK_ORDER_ISSUED' || t.status === 'CREW_DISPATCHED';
    return true;
  });

  return (
    <div className="w-full min-h-full bg-slate-50 text-slate-900 flex flex-col pb-28">
      {/* 1. MUNICIPALITY STAFF EXECUTIVE HEADER - Clean GovTech Light Theme */}
      <header className="sticky top-0 z-30 bg-white border-b border-slate-200 px-4 py-3 shadow-xs">
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2.5 min-w-0">
            <div className="w-9 h-9 rounded-xl bg-slate-100 border border-slate-200 flex items-center justify-center text-slate-700 shrink-0">
              <Building2 className="w-5 h-5 text-slate-700" />
            </div>
            <div className="min-w-0">
              <div className="flex items-center gap-1.5 flex-wrap">
                <h1 className="text-sm font-bold text-slate-900 tracking-tight truncate">
                  {getTechnicalTerm('Municipality Staff Grievance Triage', language)}
                </h1>
                <span className="text-[9px] font-bold px-2 py-0.5 rounded-full bg-blue-50 text-blue-700 border border-blue-200 uppercase tracking-wider">
                  MUNICIPALITY ADMIN
                </span>
              </div>
              <p className="text-[10px] font-mono text-slate-500 mt-0.5 truncate">
                {getTechnicalTerm('Ward 193 / 112 • Digital Twin Executive Triage Panel', language)}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-1 px-2.5 py-1 rounded-full bg-rose-50 border border-rose-200 text-[10px] font-mono font-bold text-rose-700 shrink-0 whitespace-nowrap shadow-2xs">
            <span className="w-1.5 h-1.5 rounded-full bg-rose-500 animate-pulse" />
            <span>{totalFlags} {getTechnicalTerm('FLAGS', language)}</span>
          </div>
        </div>

        {/* Executive KPI Stats Bar */}
        <div className="grid grid-cols-4 gap-2 mt-3 pt-2.5 border-t border-slate-100 text-center">
          <div className="bg-slate-50 p-2 rounded-xl border border-slate-200/80 shadow-2xs">
            <div className="text-[14px] font-bold text-slate-900 font-mono">{tickets.length}</div>
            <div className="text-[9px] uppercase text-slate-500 font-medium mt-0.5">{getTechnicalTerm('Active Cases', language)}</div>
          </div>
          <div className="bg-slate-50 p-2 rounded-xl border border-slate-200/80 shadow-2xs">
            <div className="text-[14px] font-bold text-emerald-600 font-mono">
              {tickets.filter((t) => t.isCitizenVerified).length}
            </div>
            <div className="text-[9px] uppercase text-slate-500 font-medium mt-0.5">{getTechnicalTerm('Citizen Verified', language)}</div>
          </div>
          <div className="bg-slate-50 p-2 rounded-xl border border-slate-200/80 shadow-2xs">
            <div className="text-[14px] font-bold text-amber-600 font-mono">
              {tickets.filter((t) => t.status === 'WARD_OFFICER_REVIEW' || t.status === 'AEE_SANCTION_PENDING').length}
            </div>
            <div className="text-[9px] uppercase text-slate-500 font-medium mt-0.5">{getTechnicalTerm('Escalating', language)}</div>
          </div>
          <div className="bg-slate-50 p-2 rounded-xl border border-slate-200/80 shadow-2xs">
            <div className="text-[14px] font-bold text-blue-600 font-mono">
              {tickets.filter((t) => t.status === 'SUBDIVISION_EXECUTION' || t.status === 'CREW_DISPATCHED').length}
            </div>
            <div className="text-[9px] uppercase text-slate-500 font-medium mt-0.5">{getTechnicalTerm('In Execution', language)}</div>
          </div>
        </div>

        {/* Filter Bar */}
        <div className="flex items-center gap-1.5 mt-3 overflow-x-auto scrollbar-none">
          <button
            onClick={() => setFilter('ALL')}
            className={`px-3 py-1 rounded-full text-[10.5px] font-bold uppercase tracking-wider transition-all cursor-pointer whitespace-nowrap ${
              filter === 'ALL'
                ? 'bg-slate-900 text-white shadow-xs'
                : 'bg-white text-slate-600 hover:bg-slate-50 border border-slate-200'
            }`}
          >
            {getTechnicalTerm('All Tickets', language)} ({tickets.length})
          </button>
          <button
            onClick={() => setFilter('P1')}
            className={`px-3 py-1 rounded-full text-[10.5px] font-bold uppercase tracking-wider transition-all cursor-pointer whitespace-nowrap ${
              filter === 'P1'
                ? 'bg-rose-600 text-white shadow-xs'
                : 'bg-white text-slate-600 hover:bg-slate-50 border border-slate-200'
            }`}
          >
            🚨 {getTechnicalTerm('P1 Critical', language)}
          </button>
          <button
            onClick={() => setFilter('PENDING')}
            className={`px-3 py-1 rounded-full text-[10.5px] font-bold uppercase tracking-wider transition-all cursor-pointer whitespace-nowrap ${
              filter === 'PENDING'
                ? 'bg-amber-600 text-white shadow-xs'
                : 'bg-white text-slate-600 hover:bg-slate-50 border border-slate-200'
            }`}
          >
            ⏳ {getTechnicalTerm('Awaiting Work Order', language)}
          </button>
          <button
            onClick={() => setFilter('DISPATCHED')}
            className={`px-3 py-1 rounded-full text-[10.5px] font-bold uppercase tracking-wider transition-all cursor-pointer whitespace-nowrap ${
              filter === 'DISPATCHED'
                ? 'bg-blue-600 text-white shadow-xs'
                : 'bg-white text-slate-600 hover:bg-slate-50 border border-slate-200'
            }`}
          >
            🛠️ {getTechnicalTerm('Crew Dispatched', language)}
          </button>
        </div>
      </header>

      {/* Standard Non-Intrusive Floating Toast */}
      {toastMessage && (
        <CivicFloatingToast
          message={toastMessage}
          variant="success"
          onClose={() => setToastMessage(null)}
        />
      )}

      {/* 2. INCOMING COMPLAINTS TRIAGE QUEUE */}
      <div className="p-3.5 space-y-3.5 flex-1">
        {filteredTickets.map((ticket) => {
          const defectFlags = getFlagCount(ticket.assetId);

          return (
            <div
              key={ticket.id}
              className="bg-white rounded-2xl border border-slate-200/90 p-4 shadow-sm hover:shadow-md space-y-3 text-left transition-all text-slate-900"
            >
              {/* Ticket Top Meta Header */}
              <div className="flex items-start justify-between gap-2">
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-mono text-xs font-bold text-slate-800">{ticket.id}</span>
                    <span
                      className="text-[9px] font-extrabold uppercase px-1.5 py-0.5 rounded shadow"
                      style={{ backgroundColor: ticket.severityColor }}
                    >
                      {ticket.severity} {getTechnicalTerm('CRITICAL', language)}
                    </span>
                    <span className="text-[10px] text-slate-400 font-mono">{ticket.reportedTime}</span>
                  </div>
                  <h3 className="text-sm font-bold text-slate-900 mt-1 leading-snug">{getTechnicalTerm(ticket.title, language)}</h3>
                </div>

                {/* Live Citizen Flag Counter Badge */}
                <div className="flex items-center gap-1 bg-rose-50 border border-rose-200 px-2 py-1 rounded-lg text-rose-700 shrink-0">
                  <span className="text-xs">🚩</span>
                  <span className="text-[10.5px] font-mono font-bold">{defectFlags} {getTechnicalTerm('Flags', language)}</span>
                </div>
              </div>

              {/* Location & Coordinates */}
              <div className="flex items-start gap-1.5 text-xs text-slate-700 bg-slate-50 p-2.5 rounded-xl border border-slate-200/80">
                <MapPin className="w-3.5 h-3.5 text-rose-400 shrink-0 mt-0.5" />
                <div className="flex-1">
                  <div className="font-semibold text-slate-800">{ticket.location}</div>
                  <div className="text-[10px] font-mono text-slate-500 mt-0.5">
                    {ticket.ward} • {ticket.coordinates}
                  </div>
                </div>
                <div className="text-right shrink-0">
                  <span
                    className={`text-[9.5px] font-bold px-1.5 py-0.5 rounded ${
                      ticket.slaBreach ? 'bg-red-500/20 text-red-400 border border-red-500/40' : 'text-amber-400'
                    }`}
                  >
                    {getTechnicalTerm(ticket.slaRemaining, language)}
                  </span>
                </div>
              </div>

              {/* Evidence Photo & Description */}
              <div className="grid grid-cols-3 gap-2.5 items-center">
                <div className="relative aspect-[4/3] rounded-xl overflow-hidden border border-white/10 bg-black">
                  <img
                    src={ticket.photoUrl}
                    alt={ticket.title}
                    className="w-full h-full object-cover"
                  />
                  <div className="absolute bottom-1 left-1 bg-black/75 px-1 rounded text-[8.5px] font-mono text-white">
                    {getTechnicalTerm('GROUND PROOF', language)}
                  </div>
                </div>

                <div className="col-span-2 space-y-1 text-xs">
                  <p className="text-slate-600 text-xs leading-relaxed line-clamp-2">
                    {getTechnicalTerm(ticket.description, language)}
                  </p>
                  <div className="text-[10px] text-slate-400">
                    {getTechnicalTerm('Reported by:', language)} <span className="text-slate-700 font-semibold">{getTechnicalTerm(ticket.reporterName, language)}</span>
                  </div>
                  <div className="flex items-center gap-1 text-[10px] text-teal-400 font-semibold">
                    <Wrench className="w-3 h-3" />
                    <span className="truncate">{getTechnicalTerm(ticket.assignedContractor, language)}</span>
                  </div>
                </div>
              </div>

              {/* Clean Option 2 Line Display */}
              {ticket.environmentalImpact && (
                <div className="flex items-start gap-2 p-2.5 rounded-xl bg-amber-50/70 border border-amber-200 text-xs text-amber-900">
                  <AlertTriangle className="w-3.5 h-3.5 text-amber-400 shrink-0 mt-0.5" />
                  <div>
                    <span className="text-[9.5px] uppercase font-bold text-amber-800 block tracking-wider">
                      Environmental Impact
                    </span>
                    <p className="text-[11px] text-amber-950 leading-snug">
                      {getTechnicalTerm(ticket.environmentalImpact, language)}
                    </p>
                  </div>
                </div>
              )}

              {/* Status Badge Strip with Citizen-Verified Indicator */}
              <div className="flex items-center justify-between text-xs pt-2 border-t border-slate-100">
                <div className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
                  <span className="text-[11px] font-bold text-slate-700">{getTechnicalTerm(ticket.statusLabel, language)}</span>
                </div>

                {ticket.workOrderNumber && (
                  <span className="text-[9.5px] font-mono bg-blue-500/20 text-blue-300 px-2 py-0.5 rounded border border-blue-500/30">
                    WO: {ticket.workOrderNumber}
                  </span>
                )}
              </div>

              {/* 4-TIER MUNICIPAL ESCALATION & HIERARCHY FORWARDING LOOP */}
              <div className="grid grid-cols-2 gap-2 pt-1">
                {/* Tier 1: Ward Officer Review -> Forward to AEE */}
                {(ticket.status === 'WARD_OFFICER_REVIEW' || ticket.status === 'PENDING_TRIAGE') && (
                  <button
                    onClick={() => handleForwardToAEE(ticket.id)}
                    className="col-span-2 h-10 rounded-xl bg-urbanTeal hover:bg-teal-600 text-white font-bold text-xs flex items-center justify-center gap-2 shadow-lg shadow-teal-950/40 transition-all cursor-pointer"
                  >
                    <FileCheck className="w-4 h-4 text-amber-300" />
                    <span>{getTechnicalTerm('Escalate to AEE for Budget Sanction ➔', language)}</span>
                  </button>
                )}

                {/* Tier 2: AEE Budget Sanction -> Forward to Sub-Division Engineering */}
                {ticket.status === 'AEE_SANCTION_PENDING' && (
                  <button
                    onClick={() => handleForwardToSubdivision(ticket.id)}
                    className="col-span-2 h-10 rounded-xl bg-amber-600 hover:bg-amber-500 text-white font-bold text-xs flex items-center justify-center gap-2 shadow-lg transition-all cursor-pointer"
                  >
                    <Building2 className="w-4 h-4" />
                    <span>Sanction Budget & Forward to Sub-Division ➔</span>
                  </button>
                )}

                {/* Tier 3: Sub-Division Engineering Execution -> Remediate & Close */}
                {(ticket.status === 'SUBDIVISION_EXECUTION' || ticket.status === 'CREW_DISPATCHED' || ticket.status === 'WORK_ORDER_ISSUED') && (
                  <button
                    onClick={() => handleMarkResolved(ticket.id)}
                    className="col-span-2 h-10 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-xs flex items-center justify-center gap-2 shadow-lg transition-all cursor-pointer"
                  >
                    <CheckCircle2 className="w-4 h-4" />
                    <span>Mark Executed & Remediated (Close Loop)</span>
                  </button>
                )}

                {ticket.status === 'RESOLVED' && (
                  <div className="col-span-2 h-9 rounded-xl bg-emerald-950/50 border border-emerald-500/40 text-emerald-300 font-bold text-xs flex items-center justify-center gap-1.5">
                    <Check className="w-4 h-4 text-emerald-400 stroke-[3]" />
                    <span>Remediation Closed • Citizen Notified via Live Webhook</span>
                  </div>
                )}

                {/* 1. Dedicated Asset Inspection Window Button */}
                <button
                  onClick={() => handleInspectTicket(ticket)}
                  className="h-9 rounded-xl bg-slate-50 hover:bg-slate-100 text-slate-700 font-semibold text-xs flex items-center justify-center gap-1.5 border border-slate-200 transition-colors cursor-pointer shadow-2xs"
                >
                  <ExternalLink className="w-3.5 h-3.5 text-teal-300" />
                  <span>Inspect Asset Window</span>
                </button>

                {/* 2. Open 3D Twin Corridor */}
                <button
                  onClick={() => navigate('/explore')}
                  className="h-9 rounded-xl bg-slate-50 hover:bg-slate-100 text-slate-700 font-semibold text-xs flex items-center justify-center gap-1.5 border border-slate-200 transition-colors cursor-pointer shadow-2xs"
                >
                  <Eye className="w-3.5 h-3.5 text-teal-400" />
                  <span>3D Digital Twin</span>
                </button>
              </div>
            </div>
          );
        })}
      </div>

      {/* 3. EXECUTIVE ASSET INSPECTION PANEL (MODAL) */}
      {inspectingTicket && (
        <div className="fixed inset-0 z-[70] bg-black/85 backdrop-blur-md flex items-center justify-center p-3 pb-24 sm:pb-4 animate-fade-in pointer-events-auto">
          <div className="relative max-w-lg w-full bg-white text-slate-900 rounded-3xl border border-slate-200 overflow-hidden shadow-2xl flex flex-col max-h-[calc(100%-80px)]">
            {/* Header */}
            <div className="flex items-center justify-between p-3.5 border-b border-slate-200 bg-slate-50">
              <div className="flex items-center gap-2.5">
                <div className="w-8 h-8 rounded-xl bg-teal-500/20 border border-teal-500/40 flex items-center justify-center text-base">
                  🏢
                </div>
                <div>
                  <div className="flex items-center gap-2">
                    <h3 className="text-xs font-bold text-slate-900 font-mono">
                      {inspectingTicket.id}
                    </h3>
                    <span
                      className="text-[9px] font-extrabold uppercase px-1.5 py-0.5 rounded shadow text-white"
                      style={{ backgroundColor: inspectingTicket.severityColor }}
                    >
                      {inspectingTicket.severity}
                    </span>
                    <span className="text-[9px] font-bold px-1.5 py-0.5 rounded bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">
                      {inspectingTicket.isCitizenVerified ? 'Citizen-Verified ✓' : 'AI-Detected'}
                    </span>
                  </div>
                  <p className="text-[11px] text-slate-600 font-medium truncate mt-0.5">
                    {inspectingTicket.title}
                  </p>
                </div>
              </div>
              <button
                onClick={() => setInspectingTicket(null)}
                className="w-7 h-7 rounded-full bg-slate-200 hover:bg-slate-300 flex items-center justify-center text-slate-700 cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            {/* Content Body */}
            <div className="p-4 space-y-3.5 overflow-y-auto">
              {/* Evidence Photo */}
              <div className="relative aspect-[16/9] w-full rounded-xl overflow-hidden border border-white/10 bg-black">
                <img
                  src={inspectingTicket.photoUrl}
                  alt={inspectingTicket.title}
                  className="w-full h-full object-cover"
                />
                <div className="absolute top-2 left-2 bg-black/75 px-2 py-0.5 rounded-full text-[9px] text-teal-300 font-mono flex items-center gap-1 border border-white/15">
                  <MapPin className="w-3 h-3 text-rose-400" />
                  <span>{inspectingTicket.coordinates}</span>
                </div>
                <div className="absolute bottom-2 right-2 bg-black/75 px-2 py-0.5 rounded text-[9px] font-bold text-white font-mono border border-white/20">
                  FLAG COUNT: {getFlagCount(inspectingTicket.assetId)}
                </div>
              </div>

              {/* Option 2: Clean Two-Line Presentation */}
              <div className="p-3 rounded-xl bg-slate-50 border border-slate-200 space-y-2">
                <div className="flex items-start gap-1.5 text-xs">
                  <MapPin className="w-3.5 h-3.5 text-teal-400 shrink-0 mt-0.5" />
                  <span className="font-semibold text-slate-800">
                    Location: {inspectingTicket.location}
                  </span>
                </div>
                {inspectingTicket.environmentalImpact && (
                  <div className="flex items-start gap-1.5 text-xs">
                    <AlertTriangle className="w-3.5 h-3.5 text-amber-400 shrink-0 mt-0.5" />
                    <span className="text-amber-900">
                      Environmental Impact: {inspectingTicket.environmentalImpact}
                    </span>
                  </div>
                )}
              </div>

              {/* Telemetry & Department Details */}
              <div className="grid grid-cols-2 gap-2 text-xs">
                <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-200">
                  <span className="text-[10px] text-slate-400 font-mono block uppercase">Ward & Sector</span>
                  <span className="text-xs font-semibold text-slate-800 block truncate">{inspectingTicket.ward}</span>
                </div>
                <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-200">
                  <span className="text-[10px] text-slate-400 font-mono block uppercase">SLA Window</span>
                  <span className="text-xs font-semibold text-amber-300 block truncate">{inspectingTicket.slaRemaining}</span>
                </div>
                <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-200">
                  <span className="text-[10px] text-slate-400 font-mono block uppercase">Reporter</span>
                  <span className="text-xs font-semibold text-slate-800 block truncate">{inspectingTicket.reporterName}</span>
                </div>
                <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-200">
                  <span className="text-[10px] text-slate-400 font-mono block uppercase">Contractor</span>
                  <span className="text-xs font-semibold text-teal-300 block truncate">{inspectingTicket.assignedContractor}</span>
                </div>
              </div>

              {/* Municipal Escalation Status */}
              <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-200 text-xs flex items-center justify-between">
                <div>
                  <span className="text-[9.5px] uppercase font-bold text-teal-400 block tracking-wider">
                    Current Municipal Workflow Status
                  </span>
                  <span className="text-[11px] font-bold text-slate-900">
                    {inspectingTicket.statusLabel}
                  </span>
                </div>
                {inspectingTicket.workOrderNumber && (
                  <span className="text-[10px] font-mono px-2 py-0.5 rounded bg-blue-500/20 text-blue-300 border border-blue-500/40">
                    WO: {inspectingTicket.workOrderNumber}
                  </span>
                )}
              </div>
            </div>

            {/* Modal Actions */}
            <div className="p-3 border-t border-white/10 bg-[#15233D] flex items-center gap-2 flex-wrap">
              {inspectingTicket.status === 'WARD_OFFICER_REVIEW' && (
                <button
                  onClick={() => handleForwardToAEE(inspectingTicket.id)}
                  className="h-9 px-3 rounded-xl bg-gradient-to-r from-amber-500 to-amber-600 hover:from-amber-600 hover:to-amber-700 text-slate-950 font-bold text-xs flex items-center justify-center gap-1.5 transition-all cursor-pointer shadow-md"
                >
                  <ArrowUpRight className="w-4 h-4 stroke-[2.5]" />
                  <span>Escalate to AEE →</span>
                </button>
              )}
              {inspectingTicket.status === 'AEE_SANCTION_PENDING' && (
                <button
                  onClick={() => handleForwardToSubdivision(inspectingTicket.id)}
                  className="h-9 px-3 rounded-xl bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-700 hover:to-indigo-700 text-white font-bold text-xs flex items-center justify-center gap-1.5 transition-all cursor-pointer shadow-md"
                >
                  <CheckCircle2 className="w-4 h-4" />
                  <span>Sanction Budget →</span>
                </button>
              )}
              {inspectingTicket.status === 'SUBDIVISION_EXECUTION' && (
                <button
                  onClick={() => handleMarkResolved(inspectingTicket.id)}
                  className="h-9 px-3 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-xs flex items-center justify-center gap-1.5 transition-all cursor-pointer shadow-md"
                >
                  <Check className="w-4 h-4 stroke-[3]" />
                  <span>Mark Remediated ✓</span>
                </button>
              )}
              <button
                onClick={() => {
                  setInspectingTicket(null);
                  navigate('/explore');
                }}
                className="flex-1 h-9 rounded-xl bg-white/10 hover:bg-white/20 text-white font-semibold text-xs flex items-center justify-center gap-1.5 transition-all cursor-pointer"
              >
                <Eye className="w-3.5 h-3.5 text-teal-400" />
                <span>Open in 3D Twin</span>
              </button>
              <button
                onClick={() => setInspectingTicket(null)}
                className="h-9 px-4 rounded-xl bg-urbanTeal hover:bg-teal-600 text-white font-bold text-xs flex items-center justify-center transition-all cursor-pointer"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default MunicipalGrievanceTriage;
