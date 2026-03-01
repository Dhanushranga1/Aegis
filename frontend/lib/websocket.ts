import { Client, IMessage } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import type { ShadowApiAlert } from "./types";

const WS_URL = process.env.NEXT_PUBLIC_WS_URL ?? "http://localhost:8080/ws";

/**
 * Creates and manages a STOMP WebSocket connection to the Aegis backend.
 *
 * <p>Connects to the STOMP endpoint at {@code /ws} using SockJS fallback and
 * subscribes to {@code /topic/alerts} to receive real-time shadow API and
 * deprecated-usage notifications.</p>
 *
 * @param onAlert   callback invoked when an alert is received from the backend
 * @param onConnect optional callback invoked when the connection is established
 * @returns a disconnect function to cleanly close the connection
 */
export function connectAlertsWebSocket(
  onAlert: (alert: ShadowApiAlert) => void,
  onConnect?: () => void
): () => void {
  const client = new Client({
    webSocketFactory: () => new SockJS(WS_URL),
    reconnectDelay: 5000,
    onConnect: () => {
      onConnect?.();
      client.subscribe("/topic/alerts", (message: IMessage) => {
        try {
          const alert: ShadowApiAlert = JSON.parse(message.body);
          onAlert(alert);
        } catch {
          // Ignore malformed alert messages
        }
      });
    },
    onDisconnect: () => {
      // Connection closed — client will auto-reconnect after reconnectDelay
    },
    onStompError: () => {
      // STOMP protocol error — client will auto-reconnect
    },
  });

  client.activate();

  return () => {
    client.deactivate();
  };
}
