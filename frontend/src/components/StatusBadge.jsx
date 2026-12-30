const STATUS_STYLES = {
  SUBMITTED:          'bg-paper text-ink-soft border-paper-line',
  RECEIVED:           'bg-blue-50 text-blue-800 border-blue-200',
  REJECTED:           'bg-alert-soft text-alert border-alert/30',
  ACTION_IN_PROGRESS: 'bg-yellow-50 text-yellow-800 border-yellow-300',
  RND_ASSIGNED:       'bg-purple-50 text-purple-800 border-purple-200',
  RND_IN_REVIEW:      'bg-purple-100 text-purple-900 border-purple-300',
  RND_RETURNED:       'bg-orange-50 text-orange-800 border-orange-200',
  CLOSED:             'bg-confirm-soft text-confirm border-confirm/30',
};

const LABELS = {
  SUBMITTED: 'Submitted',
  RECEIVED: 'Received',
  REJECTED: 'Rejected',
  ACTION_IN_PROGRESS: 'Action in progress',
  RND_ASSIGNED: 'R&D assigned',
  RND_IN_REVIEW: 'R&D reviewing',
  RND_RETURNED: 'R&D returned',
  CLOSED: 'Closed',
};

export default function StatusBadge({ status }) {
  return (
    <span className={`seal-badge ${STATUS_STYLES[status] || 'bg-paper border-paper-line'}`}>
      {LABELS[status] || status}
    </span>
  );
}
