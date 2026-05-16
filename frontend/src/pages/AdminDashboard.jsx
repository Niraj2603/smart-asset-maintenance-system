import { useEffect, useMemo, useState } from 'react';
import { toast } from 'react-toastify';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import api from '../api/client.js';
import { subscribeToMachineUpdates } from '../api/machineSocket.js';
import StatusBadge from '../components/StatusBadge.jsx';

const SECTIONS = [
  { id: 'overview', label: 'Machine Overview' },
  { id: 'maintenance', label: 'Maintenance Management' },
  { id: 'history', label: 'Maintenance History' },
  { id: 'trends', label: 'Failure Trend Analysis' },
  { id: 'predictions', label: 'Maintenance Due Predictions' },
];

export default function AdminDashboard() {
  const [section, setSection] = useState('overview');
  const [machines, setMachines] = useState([]);
  const [activeTickets, setActiveTickets] = useState([]);
  const [history, setHistory] = useState([]);
  const [weekTrend, setWeekTrend] = useState([]);
  const [monthTrend, setMonthTrend] = useState([]);
  const [rank, setRank] = useState([]);
  const [predictions, setPredictions] = useState([]);
  const [selectedMachine, setSelectedMachine] = useState(null);
  const [technicianForm, setTechnicianForm] = useState({
    technicianName: '',
    technicianId: '',
    technicianMobile: '',
  });

  useEffect(() => {
    loadMachines();
    return subscribeToMachineUpdates(setMachines);
  }, []);

  useEffect(() => {
    if (section === 'maintenance') {
      loadActiveTickets();
    }
    if (section === 'history') {
      loadHistory();
    }
    if (section === 'trends') {
      loadAnalytics();
    }
    if (section === 'predictions') {
      loadPredictions();
    }
  }, [section]);

  async function loadMachines() {
    const { data } = await api.get('/machines');
    setMachines(data);
  }

  async function loadActiveTickets() {
    const { data } = await api.get('/tickets/active');
    setActiveTickets(data);
  }

  async function loadHistory() {
    const { data } = await api.get('/tickets/history');
    setHistory(data);
  }

  async function loadAnalytics() {
    const [week, month, failureRank] = await Promise.all([
      api.get('/analytics/failure-trends?period=WEEK'),
      api.get('/analytics/failure-trends?period=MONTH'),
      api.get('/analytics/failure-rank'),
    ]);
    setWeekTrend(week.data);
    setMonthTrend(month.data);
    setRank(failureRank.data);
  }

  async function loadPredictions() {
    const { data } = await api.get('/analytics/maintenance-predictions');
    setPredictions(data);
  }

  function logout() {
    localStorage.clear();
    window.location.href = '/login';
  }

  function openAssignModal(machine) {
    setSelectedMachine(machine);
    setTechnicianForm({ technicianName: '', technicianId: '', technicianMobile: '' });
  }

  async function createTicket(event) {
    event.preventDefault();
    try {
      await api.post('/tickets', {
        machineId: selectedMachine.id,
        ...technicianForm,
      });
      toast.success('Technician assigned. Machine is under maintenance.');
      setSelectedMachine(null);
      await Promise.all([loadMachines(), loadActiveTickets()]);
    } catch (error) {
      toast.error(error.response?.data?.message || 'Could not assign technician');
    }
  }

  async function updateTicketStatus(ticketId, status) {
    try {
      await api.put(`/tickets/${ticketId}/status`, { status });
      if (status === 'CLOSED') {
        toast.success('Maintenance closed. Machine is now active.');
      } else {
        toast.success('Ticket status updated.');
      }
      await Promise.all([loadActiveTickets(), loadMachines()]);
    } catch (error) {
      toast.error(error.response?.data?.message || 'Could not update ticket');
      await loadActiveTickets();
    }
  }

  const currentTitle = useMemo(
    () => SECTIONS.find((item) => item.id === section)?.label,
    [section],
  );

  return (
    <div className="app-shell">
      <header className="topbar">
        <div>
          <p className="eyebrow">Admin Console</p>
          <h1>Smart Asset Health</h1>
        </div>
        <div className="topbar-actions">
          <span>{localStorage.getItem('username')}</span>
          <button className="ghost-button" onClick={logout}>Logout</button>
        </div>
      </header>
      <aside className="sidebar">
        {SECTIONS.map((item) => (
          <button
            key={item.id}
            className={section === item.id ? 'nav-item active' : 'nav-item'}
            onClick={() => setSection(item.id)}
          >
            {item.label}
          </button>
        ))}
      </aside>
      <main className="workspace">
        <div className="workspace-header">
          <h2>{currentTitle}</h2>
        </div>
        {section === 'overview' && (
          <MachineOverview machines={machines} onAssign={openAssignModal} />
        )}
        {section === 'maintenance' && (
          <MaintenanceManagement tickets={activeTickets} onStatusChange={updateTicketStatus} />
        )}
        {section === 'history' && <MaintenanceHistory tickets={history} />}
        {section === 'trends' && (
          <FailureTrends
            weekTrend={weekTrend}
            monthTrend={monthTrend}
            rank={rank}
          />
        )}
        {section === 'predictions' && <MaintenancePredictions predictions={predictions} />}
      </main>
      {selectedMachine && (
        <div className="modal-backdrop" role="presentation">
          <form className="modal" onSubmit={createTicket}>
            <div>
              <p className="eyebrow">Assign Technician</p>
              <h3>{selectedMachine.name}</h3>
            </div>
            <label>
              Technician Name
              <input
                value={technicianForm.technicianName}
                onChange={(event) => setTechnicianForm({
                  ...technicianForm,
                  technicianName: event.target.value,
                })}
                required
              />
            </label>
            <label>
              Technician ID
              <input
                value={technicianForm.technicianId}
                onChange={(event) => setTechnicianForm({
                  ...technicianForm,
                  technicianId: event.target.value,
                })}
                required
              />
            </label>
            <label>
              Technician Mobile Number
              <input
                value={technicianForm.technicianMobile}
                onChange={(event) => setTechnicianForm({
                  ...technicianForm,
                  technicianMobile: event.target.value,
                })}
                required
              />
            </label>
            <div className="modal-actions">
              <button type="button" className="ghost-button" onClick={() => setSelectedMachine(null)}>
                Cancel
              </button>
              <button className="danger-button" type="submit">Submit</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}

function MachineOverview({ machines, onAssign }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Machine ID</th>
            <th>Machine Name</th>
            <th>Manufacturer</th>
            <th>Model No.</th>
            <th>Purchase Date</th>
            <th>Warranty Expiry</th>
            <th>Health Status</th>
            <th>Maintenance Status</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {machines.map((machine) => (
            <tr key={machine.id}>
              <td>{machine.id}</td>
              <td>{machine.name}</td>
              <td>{machine.manufacturerName}</td>
              <td>{machine.modelNumber}</td>
              <td>{machine.purchaseDate}</td>
              <td>{machine.warrantyExpiryDate}</td>
              <td><StatusBadge value={machine.healthStatus} /></td>
              <td>{machine.isUnderMaintenance ? 'Under Maintenance' : 'Active'}</td>
              <td>
                {machine.healthStatus === 'CRITICAL' && !machine.isUnderMaintenance && (
                  <button className="danger-button compact" onClick={() => onAssign(machine)}>
                    Assign Technician
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function MaintenanceManagement({ tickets, onStatusChange }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Machine Name</th>
            <th>Technician Name</th>
            <th>Technician ID</th>
            <th>Technician Mobile</th>
            <th>Status</th>
            <th>Opened At</th>
          </tr>
        </thead>
        <tbody>
          {tickets.map((ticket) => (
            <tr key={ticket.id}>
              <td>{ticket.machineName}</td>
              <td>{ticket.technicianName}</td>
              <td>{ticket.technicianId}</td>
              <td>{ticket.technicianMobile}</td>
              <td>
                <select
                  value={ticket.status}
                  onChange={(event) => onStatusChange(ticket.id, event.target.value)}
                >
                  <option value="OPEN">OPEN</option>
                  <option value="IN_PROGRESS">IN_PROGRESS</option>
                  <option value="CLOSED">CLOSED</option>
                </select>
              </td>
              <td>{formatDateTime(ticket.openedAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function MaintenanceHistory({ tickets }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Machine Name</th>
            <th>Technician Name</th>
            <th>Technician ID</th>
            <th>Technician Mobile</th>
            <th>Opened At</th>
            <th>Closed At</th>
          </tr>
        </thead>
        <tbody>
          {tickets.map((ticket) => (
            <tr key={ticket.id}>
              <td>{ticket.machineName}</td>
              <td>{ticket.technicianName}</td>
              <td>{ticket.technicianId}</td>
              <td>{ticket.technicianMobile}</td>
              <td>{formatDateTime(ticket.openedAt)}</td>
              <td>{formatDateTime(ticket.closedAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function FailureTrends({ weekTrend, monthTrend, rank }) {
  return (
    <div className="analytics-grid">
      <ChartPanel title="CRITICAL Alerts - Last 7 Days" data={weekTrend} />
      <ChartPanel title="CRITICAL Alerts - Last 30 Days" data={monthTrend} />
      <section className="panel span-2">
        <h3>Failure Rank</h3>
        <div className="table-wrap flat">
          <table>
            <thead>
              <tr>
                <th>Machine Name</th>
                <th>Total Critical Count</th>
              </tr>
            </thead>
            <tbody>
              {rank.map((row) => (
                <tr key={row.machineId}>
                  <td>{row.machineName}</td>
                  <td>{row.criticalCount}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}

function ChartPanel({ title, data }) {
  return (
    <section className="panel">
      <h3>{title}</h3>
      <div className="chart-box">
        <ResponsiveContainer width="100%" height={280}>
          <BarChart data={data}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="machineName" tick={{ fontSize: 11 }} />
            <YAxis allowDecimals={false} />
            <Tooltip />
            <Legend />
            <Bar dataKey="criticalCount" name="Critical" fill="#c0392b" />
          </BarChart>
        </ResponsiveContainer>
      </div>
    </section>
  );
}

function MaintenancePredictions({ predictions }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Machine Name</th>
            <th>Reason</th>
            <th>Days Since Last Maintenance</th>
            <th>Recent Warning Count</th>
          </tr>
        </thead>
        <tbody>
          {predictions.map((prediction) => (
            <tr key={prediction.machineId}>
              <td>{prediction.machineName}</td>
              <td><StatusBadge value={prediction.reason} type="reason" /></td>
              <td>{prediction.daysSinceLastMaintenance ?? 'Never maintained'}</td>
              <td>{prediction.recentWarningCount}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function formatDateTime(value) {
  if (!value) {
    return '-';
  }
  return new Date(value).toLocaleString();
}
