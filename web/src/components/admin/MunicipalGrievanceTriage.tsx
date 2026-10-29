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
  ExternalLink
} from 'lucide-react';
import { useFlagSync } from '../../context/FlagSyncContext';

interface TriageTicket {
  id: string;
  assetId: string;
  title: string;
  category: string;
  categoryLabel: string;
  severity: 'P1' | 'P2' | 'P3';
  severityColor: string;
  location: string;
  ward: string;
  coordinates: string;
  slaRemaining: string;
  slaBreach: boolean;
  reporterName: string;
  reportedTime: string;
  photoUrl: string;
  assignedContractor: string;
  status: 'PENDING_TRIAGE' | 'WORK_ORDER_ISSUED' | 'CREW_DISPATCHED' | 'RESOLVED';
  statusLabel: string;
  workOrderNumber?: string;
  description: string;
}

const INITIAL_TRIAGE_TICKETS: TriageTicket[] = [
  {
    id: '#BBMP-PT-8842',
    assetId: 'POTHOLE',
    title: 'Waterlogged Carriageway Crater',
    category: 'POTHOLES',
    categoryLabel: 'Road Cavity Defect',
    severity: 'P1',
    severityColor: '#EF4444',
    location: 'Bannerghatta Main Road, under Metro Viaduct',
    ward: 'Ward 193 (Arakere Arterial)',
    coordinates: '12.8984° N, 77.5996° E',
    slaRemaining: '3h 45m SLA remaining',
    slaBreach: false,
    reporterName: 'Arjun Kumar (Citizen ID #CK-8912)',
    reportedTime: 'Today, 09:15 AM',
    photoUrl: '/assets/civic_issues/pothole_waterlogged_ground.png',
    assignedContractor: 'BBMP Road Infrastructure Cell (Batch C)',
    status: 'PENDING_TRIAGE',
    statusLabel: 'Pending Municipal Triage',
    description: 'Deep waterlogged depression in central lane. Auto rickshaws and two-wheelers forced to swerve into oncoming traffic.',
  },
  {
    id: '#BBMP-SW-8839',
    assetId: 'GARBAGE_DUMP',
    title: 'Sidewalk Solid Waste Black-Spot',
    category: 'GARBAGE',
    categoryLabel: 'Solid Waste Hazard',
    severity: 'P1',
    severityColor: '#F97316',
    location: '4th Block, Jayanagar Commercial Corridor',
    ward: 'Ward 168 (Jayanagar)',
    coordinates: '12.9299° N, 77.5833° E',
    slaRemaining: '1h 15m (Urgent SLA)',
    slaBreach: false,
    reporterName: 'Sneha Rao (Verified Resident)',
    reportedTime: 'Today, 08:30 AM',
    photoUrl: '/assets/civic_issues/garbage_dump_ground.jpg',
    assignedContractor: 'BBMP Solid Waste Management (SWM Tipper Gang 4)',
    status: 'WORK_ORDER_ISSUED',
    statusLabel: 'Work Order #WO-4919 Dispatched',
    workOrderNumber: 'WO-4919',
    description: 'Commercial waste blocking pedestrian footpath. Creates public health nuisance and road narrowing.',
  },
  {
    id: '#BBMP-MH-8821',
    assetId: 'MANHOLE',
    title: 'Overflowing Sewer Chamber',
    category: 'DRAINAGE',
    categoryLabel: 'Underground Sewerage',
    severity: 'P1',
    severityColor: '#DC2626',
    location: '11th Main Road, Koramangala',
    ward: 'Ward 112 (Koramangala Commercial)',
    coordinates: '12.9345° N, 77.6254° E',
    slaRemaining: 'Breach Warning (< 45m)',
    slaBreach: true,
    reporterName: 'Karthik V (Citizen Sensor)',
    reportedTime: 'Yesterday, 04:10 PM',
    photoUrl: '/assets/civic_issues/manhole_overflow_ground.jpg',
    assignedContractor: 'BWSSB Underground Drainage Division',
    status: 'CREW_DISPATCHED',
    statusLabel: 'BWSSB Suction Vehicle En Route',
    workOrderNumber: 'BWSSB-WO-1082',
    description: 'Sewage overflowing onto pedestrian lane. Requires immediate desilting and collar leveling.',
  },
  {
    id: '#BBMP-RD-8804',
    assetId: 'PATCH_WORK',
    title: 'Road Cavity & Surface Depression',
    category: 'ROADWORK',
    categoryLabel: 'Asphalt Deterioration',
    severity: 'P2',
    severityColor: '#EAB308',
    location: 'Arekere Junction Arterial',
    ward: 'Ward 193 (Arakere Arterial)',
    coordinates: '12.8942° N, 77.5968° E',
    slaRemaining: '18h SLA remaining',
    slaBreach: false,
    reporterName: 'M. Suresh (Commuter)',
    reportedTime: 'Yesterday, 06:45 PM',
    photoUrl: '/assets/civic_issues/pothole_cavity_closeup.jpg',
    assignedContractor: 'BBMP Cold-Mix Rapid Patch Gang',
    status: 'PENDING_TRIAGE',
    statusLabel: 'Awaiting Batch Assignment',
    description: 'Subsided bituminous pavement resulting in severe vehicle jolts. Patch compaction required.',
  },
];

export const MunicipalGrievanceTriage: React.FC = () => {
  const navigate = useNavigate();
  const { totalFlags, getFlagCount } = useFlagSync();

  const [tickets, setTickets] = useState<TriageTicket[]>(INITIAL_TRIAGE_TICKETS);
  const [filter, setFilter] = useState<'ALL' | 'P1' | 'PENDING' | 'DISPATCHED'>('ALL');
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  const handleIssueWorkOrder = (ticketId: string) => {
    setTickets((prev) =>
      prev.map((t) => {
        if (t.id === ticketId) {
          const wo = `BBMP-WO-${Math.floor(1000 + Math.random() * 9000)}`;
          return {
            ...t,
            status: 'WORK_ORDER_ISSUED',
            statusLabel: `Work Order #${wo} Issued`,
            workOrderNumber: wo,
          };
        }
        return t;
      })
    );
    setToastMessage(`Work order issued for ${ticketId}. Contractor crew auto-dispatched.`);
    setTimeout(() => setToastMessage(null), 4000);
  };

  const handleDispatchCrew = (ticketId: string) => {
    setTickets((prev) =>
      prev.map((t) => {
        if (t.id === ticketId) {
          return {
            ...t,
            status: 'CREW_DISPATCHED',
            statusLabel: 'Contractor Gang On Site (Repair Active)',
          };
        }
        return t;
      })
    );
    setToastMessage(`Dispatched repair gang to ${ticketId}. Live telemetry enabled.`);
    setTimeout(() => setToastMessage(null), 4000);
  };

  const handleMarkResolved = (ticketId: string) => {
    setTickets((prev) =>
      prev.map((t) => {
        if (t.id === ticketId) {
          return {
            ...t,
            status: 'RESOLVED',
            statusLabel: 'Municipal Rectification Approved & Verified',
          };
        }
        return t;
      })
    );
    setToastMessage(`Ticket ${ticketId} resolved and citizen notified.`);
    setTimeout(() => setToastMessage(null), 4000);
  };

  const filteredTickets = tickets.filter((t) => {
    if (filter === 'P1') return t.severity === 'P1';
    if (filter === 'PENDING') return t.status === 'PENDING_TRIAGE';
    if (filter === 'DISPATCHED') return t.status === 'WORK_ORDER_ISSUED' || t.status === 'CREW_DISPATCHED';
    return true;
  });

  return (
    <div className="w-full min-h-full bg-slate-900 text-white flex flex-col pb-28">
      {/* 1. MUNICIPAL EXECUTIVE HEADER */}
      <header className="sticky top-0 z-30 bg-[#0B1528] border-b border-white/10 px-4 py-3 shadow-lg">
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2.5 min-w-0">
            <div className="w-9 h-9 rounded-xl bg-amber-500/20 border border-amber-500/40 flex items-center justify-center text-amber-400 shrink-0">
              <Building2 className="w-5 h-5" />
            </div>
            <div className="min-w-0">
              <div className="flex items-center gap-1.5 flex-wrap">
                <h1 className="text-sm font-bold text-white tracking-wide truncate">
                  BBMP Grievance Triage
                </h1>
                <span className="text-[8.5px] font-extrabold px-1.5 py-0.5 rounded bg-blue-500/20 text-blue-300 border border-blue-500/30 uppercase">
                  OFFICIAL
                </span>
              </div>
              <p className="text-[9.5px] font-mono text-teal-400 mt-0.5 truncate">
                Ward 193 / 112 • Chief Engineer Dashboard
              </p>
            </div>
          </div>

          <div className="flex items-center gap-1 px-2.5 py-1 rounded-full bg-rose-950/80 border border-rose-500/50 text-[9.5px] font-mono font-bold text-rose-300 animate-pulse shrink-0 whitespace-nowrap shadow-sm">
            <span>🚩</span>
            <span>{totalFlags} FLAGS</span>
          </div>
        </div>

        {/* Executive KPI Stats Bar */}
        <div className="grid grid-cols-4 gap-2 mt-3 pt-2.5 border-t border-white/10 text-center">
          <div className="bg-[#15233D] p-2 rounded-xl border border-white/5">
            <div className="text-[14px] font-bold text-white font-mono">{tickets.length}</div>
            <div className="text-[8.5px] uppercase text-slate-400 font-semibold mt-0.5">Active Cases</div>
          </div>
          <div className="bg-[#15233D] p-2 rounded-xl border border-white/5">
            <div className="text-[14px] font-bold text-amber-400 font-mono">
              {tickets.filter((t) => t.status === 'PENDING_TRIAGE').length}
            </div>
            <div className="text-[8.5px] uppercase text-slate-400 font-semibold mt-0.5">Need Triage</div>
          </div>
          <div className="bg-[#15233D] p-2 rounded-xl border border-white/5">
            <div className="text-[14px] font-bold text-teal-400 font-mono">
              {tickets.filter((t) => t.status === 'WORK_ORDER_ISSUED' || t.status === 'CREW_DISPATCHED').length}
            </div>
            <div className="text-[8.5px] uppercase text-slate-400 font-semibold mt-0.5">In Repair</div>
          </div>
          <div className="bg-[#15233D] p-2 rounded-xl border border-white/5">
            <div className="text-[14px] font-bold text-emerald-400 font-mono">
              {tickets.filter((t) => t.status === 'RESOLVED').length + 19}
            </div>
            <div className="text-[8.5px] uppercase text-slate-400 font-semibold mt-0.5">Fixed Today</div>
          </div>
        </div>

        {/* Filter Bar */}
        <div className="flex items-center gap-1.5 mt-3 overflow-x-auto scrollbar-none">
          <button
            onClick={() => setFilter('ALL')}
            className={`px-3 py-1 rounded-full text-[10.5px] font-bold uppercase tracking-wider transition-all cursor-pointer whitespace-nowrap ${
              filter === 'ALL'
                ? 'bg-urbanTeal text-white shadow-sm'
                : 'bg-white/5 text-slate-400 hover:text-white border border-white/10'
            }`}
          >
            All Tickets ({tickets.length})
          </button>
          <button
            onClick={() => setFilter('P1')}
            className={`px-3 py-1 rounded-full text-[10.5px] font-bold uppercase tracking-wider transition-all cursor-pointer whitespace-nowrap ${
              filter === 'P1'
                ? 'bg-rose-600 text-white shadow-sm'
                : 'bg-white/5 text-slate-400 hover:text-white border border-white/10'
            }`}
          >
            🚨 P1 Critical
          </button>
          <button
            onClick={() => setFilter('PENDING')}
            className={`px-3 py-1 rounded-full text-[10.5px] font-bold uppercase tracking-wider transition-all cursor-pointer whitespace-nowrap ${
              filter === 'PENDING'
                ? 'bg-amber-600 text-white shadow-sm'
                : 'bg-white/5 text-slate-400 hover:text-white border border-white/10'
            }`}
          >
            ⏳ Awaiting Work Order
          </button>
          <button
            onClick={() => setFilter('DISPATCHED')}
            className={`px-3 py-1 rounded-full text-[10.5px] font-bold uppercase tracking-wider transition-all cursor-pointer whitespace-nowrap ${
              filter === 'DISPATCHED'
                ? 'bg-blue-600 text-white shadow-sm'
                : 'bg-white/5 text-slate-400 hover:text-white border border-white/10'
            }`}
          >
            🛠️ Crew Dispatched
          </button>
        </div>
      </header>

      {/* Toast Alert */}
      {toastMessage && (
        <div className="fixed top-28 left-1/2 -translate-x-1/2 z-50 bg-emerald-600 text-white px-4 py-2 rounded-full text-xs font-semibold shadow-2xl flex items-center gap-2 pointer-events-none animate-fade-in border border-emerald-400">
          <CheckCircle2 className="w-4 h-4 text-white" />
          <span>{toastMessage}</span>
        </div>
      )}

      {/* 2. INCOMING COMPLAINTS TRIAGE QUEUE */}
      <div className="p-3.5 space-y-3.5 flex-1">
        {filteredTickets.map((ticket) => {
          const defectFlags = getFlagCount(ticket.assetId);

          return (
            <div
              key={ticket.id}
              className="bg-[#0B1528] rounded-2xl border border-white/15 p-3.5 shadow-xl space-y-3 text-left transition-all"
            >
              {/* Ticket Top Meta Header */}
              <div className="flex items-start justify-between gap-2">
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-mono text-xs font-extrabold text-teal-300">{ticket.id}</span>
                    <span
                      className="text-[9px] font-extrabold uppercase px-1.5 py-0.5 rounded shadow"
                      style={{ backgroundColor: ticket.severityColor }}
                    >
                      {ticket.severity} CRITICAL
                    </span>
                    <span className="text-[10px] text-slate-400 font-mono">{ticket.reportedTime}</span>
                  </div>
                  <h3 className="text-sm font-bold text-white mt-1 leading-snug">{ticket.title}</h3>
                </div>

                {/* Live Citizen Flag Counter Badge */}
                <div className="flex items-center gap-1 bg-rose-950/70 border border-rose-500/60 px-2 py-1 rounded-lg text-rose-300 shrink-0">
                  <span className="text-xs">🚩</span>
                  <span className="text-[10.5px] font-mono font-bold">{defectFlags} Flags</span>
                </div>
              </div>

              {/* Location & Coordinates */}
              <div className="flex items-start gap-1.5 text-xs text-slate-300 bg-[#15233D] p-2.5 rounded-xl border border-white/5">
                <MapPin className="w-3.5 h-3.5 text-rose-400 shrink-0 mt-0.5" />
                <div className="flex-1">
                  <div className="font-semibold text-slate-200">{ticket.location}</div>
                  <div className="text-[10px] font-mono text-slate-400 mt-0.5">
                    {ticket.ward} • {ticket.coordinates}
                  </div>
                </div>
                <div className="text-right shrink-0">
                  <span
                    className={`text-[9.5px] font-bold px-1.5 py-0.5 rounded ${
                      ticket.slaBreach ? 'bg-red-500/20 text-red-400 border border-red-500/40' : 'text-amber-400'
                    }`}
                  >
                    {ticket.slaRemaining}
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
                    GROUND PROOF
                  </div>
                </div>

                <div className="col-span-2 space-y-1 text-xs">
                  <p className="text-slate-300 text-[11px] leading-relaxed line-clamp-2">
                    {ticket.description}
                  </p>
                  <div className="text-[10px] text-slate-400">
                    Reported by: <span className="text-slate-200 font-semibold">{ticket.reporterName}</span>
                  </div>
                  <div className="flex items-center gap-1 text-[10px] text-teal-400 font-semibold">
                    <Wrench className="w-3 h-3" />
                    <span className="truncate">{ticket.assignedContractor}</span>
                  </div>
                </div>
              </div>

              {/* Status Badge Strip */}
              <div className="flex items-center justify-between text-xs pt-1 border-t border-white/10">
                <div className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
                  <span className="text-[10.5px] font-bold text-slate-200">{ticket.statusLabel}</span>
                </div>

                {ticket.workOrderNumber && (
                  <span className="text-[9.5px] font-mono bg-blue-500/20 text-blue-300 px-2 py-0.5 rounded border border-blue-500/30">
                    WO: {ticket.workOrderNumber}
                  </span>
                )}
              </div>

              {/* MUNICIPAL ACTION BUTTONS */}
              <div className="grid grid-cols-2 gap-2 pt-1">
                {ticket.status === 'PENDING_TRIAGE' && (
                  <button
                    onClick={() => handleIssueWorkOrder(ticket.id)}
                    className="col-span-2 h-10 rounded-xl bg-urbanTeal hover:bg-teal-600 text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-lg shadow-teal-950/40 transition-all cursor-pointer"
                  >
                    <FileCheck className="w-4 h-4" />
                    <span>Issue Work Order & Dispatch Squad</span>
                  </button>
                )}

                {ticket.status === 'WORK_ORDER_ISSUED' && (
                  <button
                    onClick={() => handleDispatchCrew(ticket.id)}
                    className="col-span-2 h-10 rounded-xl bg-blue-600 hover:bg-blue-500 text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-lg transition-all cursor-pointer"
                  >
                    <Truck className="w-4 h-4" />
                    <span>Dispatch On-Ground Gang</span>
                  </button>
                )}

                {ticket.status === 'CREW_DISPATCHED' && (
                  <button
                    onClick={() => handleMarkResolved(ticket.id)}
                    className="col-span-2 h-10 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-lg transition-all cursor-pointer"
                  >
                    <CheckCircle2 className="w-4 h-4" />
                    <span>Approve Rectification & Close Ticket</span>
                  </button>
                )}

                {ticket.status === 'RESOLVED' && (
                  <div className="col-span-2 h-9 rounded-xl bg-emerald-950/50 border border-emerald-500/40 text-emerald-300 font-bold text-xs flex items-center justify-center gap-1.5">
                    <Check className="w-4 h-4 text-emerald-400 stroke-[3]" />
                    <span>Resolved • Work Order Closed & Verified</span>
                  </div>
                )}

                {/* Inspect on 3D Digital Twin Button */}
                <button
                  onClick={() => navigate('/explore')}
                  className="col-span-2 h-8 rounded-lg bg-white/5 hover:bg-white/10 text-slate-300 hover:text-white font-semibold text-[11px] flex items-center justify-center gap-1.5 border border-white/10 transition-colors cursor-pointer"
                >
                  <Eye className="w-3.5 h-3.5 text-teal-400" />
                  <span>Inspect Pinpoint in 3D Digital Twin ➔</span>
                </button>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default MunicipalGrievanceTriage;
