import { useEffect, useState } from "react";
import { connectChat, sendMessage, disconnectChat } from "../../utils/chatSocket";
import { useParams } from "react-router-dom";


export default function AdminChat() {
  const adminId = "49325594-f037-422e-a466-6dc5efd7b966";
  const { clientId } = useParams();
  const [messages, setMessages] = useState([]);
  const [text, setText] = useState("");

  useEffect(() => {
    connectChat(adminId, "ADMIN", (msg) => {
      setMessages(prev => [...prev, msg]);
    });

    return () => disconnectChat();
  }, []);

  const send = () => {
    sendMessage({
      senderId: adminId,
      senderRole: "ADMIN",
      receiverId: clientId,
      content: text
    });
    setText("");
  };

  return (
      <div className="chat-box">
        <h5>Chat with client {clientId}</h5>

        {messages.map((m, i) => (
            <div key={i}>
              <b>{m.senderRole}:</b> {m.content}
            </div>
        ))}

        <input
            value={text}
            onChange={e => setText(e.target.value)}
        />
        <button onClick={send}>Send</button>
      </div>
  );
}
