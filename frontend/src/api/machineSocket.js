import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { API_BASE_URL } from './client.js';

const WS_URL = API_BASE_URL.replace(/\/api$/, '/ws');

export function subscribeToMachineUpdates(onMachines) {
  const token = localStorage.getItem('token');
  const client = new Client({
    webSocketFactory: () => new SockJS(WS_URL),
    connectHeaders: token ? { Authorization: `Bearer ${token}` } : {},
    reconnectDelay: 5000,
    onConnect: () => {
      client.subscribe('/topic/machines', (message) => {
        onMachines(JSON.parse(message.body));
      });
    },
  });

  client.activate();
  return () => client.deactivate();
}
