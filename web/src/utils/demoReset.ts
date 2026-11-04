/**
 * UrbanSetu Demo Reset Utility
 * Automatically restores civic issue trackers, 3D digital twin assets,
 * defect flags, offline queues, and grievance timelines to pristine default state.
 */

export const DEFAULT_GROUND_TRUTH_GRIEVANCE = {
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

export const resetDemoStateToDefault = (options: { notify?: boolean } = {}) => {
  try {
    // 1. Reset Civic Issues Tracker & Survey Telemetry
    localStorage.removeItem('urbansetu_survey_issues');
    localStorage.removeItem('urbansetu_last_survey_telemetry');

    // 2. Reset 3D Digital Twin Verified Assets to unapproved initial state
    localStorage.removeItem('urbansetu_verified_assets');

    // 3. Reset Defect Verification Flags & Upvotes
    localStorage.removeItem('urbansetu_defect_flags');
    localStorage.removeItem('urbansetu_flagged_by_me');

    // 4. Reset Offline Report Queue
    localStorage.removeItem('urbansetu_offline_queue');

    // 5. Reset AI Chat Messages & Session ID to fresh conversation
    localStorage.removeItem('urbansetu_chat_messages');
    localStorage.setItem('urbansetu_chat_session_id', 'demo_sess_' + Math.random().toString(36).substring(2, 9));

    // 6. Reset Grievances to the single default ground-truth record
    localStorage.setItem('urbansetu_grievances', JSON.stringify([DEFAULT_GROUND_TRUTH_GRIEVANCE]));

    // 7. Reset Karma Balance to default 135
    localStorage.setItem('urbansetu_karma_balance', '135');

    // 8. Call Backend to reset database test rows
    fetch('/api/demo/reset', { method: 'POST' }).catch(() => {});

    // 9. Dispatch custom events so active React views immediately update
    window.dispatchEvent(new CustomEvent('urbansetu_demo_reset'));
    window.dispatchEvent(new CustomEvent('urbansetu_survey_issue_logged'));
    window.dispatchEvent(new CustomEvent('urbansetu_role_updated'));
    window.dispatchEvent(new CustomEvent('storage'));

    console.info('[UrbanSetu] Demo environment successfully reset to default state.');
  } catch (err) {
    console.warn('[UrbanSetu] Error during demo state reset:', err);
  }
};

