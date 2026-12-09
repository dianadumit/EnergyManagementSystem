import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

let stompClient = null;

export function connectToAlerts(userId, onAlertReceived) {
  if (!userId) {
    console.warn("connectToAlerts called without userId");
    return;
  }

  stompClient = new Client({
    webSocketFactory: () => new SockJS("http://localhost/ws"),


    reconnectDelay: 5000,

    onConnect: () => {
      console.log("WS CONNECTED for user", userId);

      stompClient.subscribe(
          `/topic/alerts/${userId}`,
          (msg) => {
            console.log("RAW WS MESSAGE:", msg.body);
            const alert = JSON.parse(msg.body);
            onAlertReceived(alert);
          }
      );
    },

    onStompError: (frame) => {
      console.error("Broker error:", frame.headers["message"]);
      console.error("Details:", frame.body);
    },

    onWebSocketError: (e) => {
      console.error("WebSocket error:", e);
    }
  });

  stompClient.activate();
}

export function disconnectWS() {
  if (stompClient) {
    stompClient.deactivate();
    stompClient = null;
  }
}
