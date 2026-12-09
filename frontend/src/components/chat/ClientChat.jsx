import { useEffect, useState } from "react";
import { connectChat, sendMessage, disconnectChat } from "../../utils/chatSocket";
import { getUserId } from "../../utils/auth";

export default function ClientChat() {
  const userId = getUserId();
  const [messages, setMessages] = useState([]);
  const [text, setText] = useState("");

  useEffect(() => {
    connectChat(userId, "CLIENT", (msg) => {
      setMessages(prev => [...prev, msg]);
    });

    return () => disconnectChat();
  }, [userId]);

  const send = () => {
    sendMessage({
      senderId: userId,
      senderRole: "CLIENT",
      content: text
    });
    setText("");
  };

  return (
      <div className="chat-box">
        <h5>Customer Support</h5>

        <div className="messages">
          {messages.map((m, i) => (
              <div key={i}>
                <b>{m.senderRole}:</b> {m.content}
              </div>
          ))}
        </div>

        <input
            value={text}
            onChange={e => setText(e.target.value)}
            placeholder="Type message..."
        />
        <button onClick={send}>Send</button>
      </div>
  );
}
