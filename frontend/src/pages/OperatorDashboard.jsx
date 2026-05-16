import { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import api from '../api/client.js';
import { subscribeToMachineUpdates } from '../api/machineSocket.js';
import StatusBadge from '../components/StatusBadge.jsx';
import { MACHINE_PARAMETERS } from '../data/machineParameters.js';

export default function OperatorDashboard() {
  const [machines, setMachines] = useState([]);
  const [values, setValues] = useState({});

  useEffect(() => {
    loadMachines();
    return subscribeToMachineUpdates(setMachines);
  }, []);

  async function loadMachines() {
    const { data } = await api.get('/machines');
    setMachines(data);
  }

  function updateValue(machineId, parameterName, value) {
    setValues((current) => ({
      ...current,
      [machineId]: {
        ...(current[machineId] || {}),
        [parameterName]: value,
      },
    }));
  }

  async function submitReading(machine) {
    const parameters = MACHINE_PARAMETERS[machine.id] || [];
    const machineValues = values[machine.id] || {};
    const missing = parameters.some((parameter) => machineValues[parameter.parameterName] === undefined
      || machineValues[parameter.parameterName] === '');

    if (missing) {
      toast.error('Enter all readings for this machine.');
      return;
    }

    try {
      await api.post('/readings', {
        machineId: machine.id,
        readings: parameters.map((parameter) => ({
          parameterName: parameter.parameterName,
          parameterValue: Number(machineValues[parameter.parameterName]),
          unit: parameter.unit,
        })),
      });
      toast.success('Reading submitted. Health status updated.');
      setValues((current) => ({ ...current, [machine.id]: {} }));
      await loadMachines();
    } catch (error) {
      const message = error.response?.data?.message || 'Cannot submit: Machine is under maintenance';
      toast.error(message.includes('under maintenance') ? 'Cannot submit: Machine is under maintenance' : message);
    }
  }

  function logout() {
    localStorage.clear();
    window.location.href = '/login';
  }

  return (
    <div className="operator-shell">
      <header className="topbar standalone">
        <div>
          <p className="eyebrow">Operator Console</p>
          <h1>Sensor Reading Entry</h1>
        </div>
        <div className="topbar-actions">
          <span>{localStorage.getItem('username')}</span>
          <button className="ghost-button" onClick={logout}>Logout</button>
        </div>
      </header>
      <main className="operator-list">
        {machines.map((machine) => {
          const disabled = machine.isUnderMaintenance;
          return (
            <section key={machine.id} className={disabled ? 'machine-card disabled' : 'machine-card'}>
              <div className="machine-card-header">
                <div>
                  <p className="eyebrow">{machine.id}</p>
                  <h2>{machine.name}</h2>
                </div>
                <div className="status-stack">
                  <StatusBadge value={machine.healthStatus} />
                  <span className={disabled ? 'maintenance-label blocked' : 'maintenance-label'}>
                    {disabled ? 'Under Maintenance' : 'Active'}
                  </span>
                </div>
              </div>
              <div className="reading-grid">
                {(MACHINE_PARAMETERS[machine.id] || []).map((parameter) => (
                  <label key={parameter.parameterName}>
                    {parameter.parameterName} ({parameter.unit})
                    <input
                      type="number"
                      step="0.01"
                      disabled={disabled}
                      value={values[machine.id]?.[parameter.parameterName] || ''}
                      onChange={(event) => updateValue(machine.id, parameter.parameterName, event.target.value)}
                    />
                  </label>
                ))}
              </div>
              <button
                className="primary-button"
                disabled={disabled}
                onClick={() => submitReading(machine)}
              >
                Submit Reading
              </button>
            </section>
          );
        })}
      </main>
    </div>
  );
}
