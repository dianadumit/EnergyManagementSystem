import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

let stompClient = null;

export function connectChat(userId, role, onMessage) {
  stompClient = new Client({
    webSocketFactory: () => new SockJS("http://localhost/ws"),
    reconnectDelay: 5000,

    onConnect: () => {
      console.log("CHAT WS CONNECTED", userId, role);

      const destination =
          role === "CLIENT"
              ? `/queue/chat.client.${userId}`
              : `/queue/chat.admin.${userId}`;

      stompClient.subscribe(destination, (msg) => {
        onMessage(JSON.parse(msg.body));
      });
    },

    onStompError: (frame) => {
      console.error("STOMP error", frame);
    }
  });

  stompClient.activate();
}

export function sendMessage(message) {
  stompClient.publish({
    destination: "/app/chat.send",
    body: JSON.stringify(message)
  });
}

export function disconnectChat() {
  if (stompClient) {
    stompClient.deactivate();
    stompClient = null;
  }
}
