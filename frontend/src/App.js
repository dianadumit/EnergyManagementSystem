import { Routes, Route, Navigate } from 'react-router-dom';
import NavBar from './components/NavBar';
import UserList from './components/users/UserList';
import DeviceList from './components/devices/DeviceList';
import Assignments from './components/assignments/Assignments';
import Login from './components/auth/Login';
import RequireRole from './utils/RequireRole';
import EnergyChartPage from "./components/devices/EnergyChartPage";
import 'react-toastify/dist/ReactToastify.css';
import { ToastContainer } from 'react-toastify';
import ClientChat from "./components/chat/ClientChat";
import AdminChat from "./components/chat/AdminChat";
import ClientDevices from './components/devices/ClientDevices';

export default function App() {
  return (
      <>
        <NavBar />
        <ToastContainer />
        <Routes>

          <Route path="/" element={<Navigate to="/login" />} />
          <Route path="/login" element={<Login />} />

          {/*ADMIN DASHBOARD*/}
          <Route
              path="/users"
              element={<RequireRole role="ADMIN"><UserList /></RequireRole>}
          />
          <Route
              path="/devices"
              element={<RequireRole role="ADMIN"><DeviceList /></RequireRole>}
          />
          <Route
              path="/assign"
              element={<RequireRole role="ADMIN"><Assignments /></RequireRole>}
          />

          <Route path="/admin/chat/:clientId" element={<RequireRole role="ADMIN"><AdminChat /></RequireRole>} />


          {/*CLIENT DASHBOARD*/}
          <Route
              path="/client/devices"
              element={<RequireRole role="CLIENT"><ClientDevices /></RequireRole>}
          />
          <Route path="/client/chat" element={<RequireRole role="CLIENT"><ClientChat /></RequireRole>} />
          <Route path="/energy/:deviceId" element={<EnergyChartPage />} />
          <Route path="*" element={<div className="container-narrow mt-32">Not found</div>} />

          {/*CLIENT CHAT*/}
          <Route
              path="/client/chat"
              element={
                <RequireRole role="CLIENT">
                  <ClientChat />
                </RequireRole>
              }
          />

          {/*ADMIN CHAT*/}
          <Route
              path="/admin/chat/:clientId"
              element={
                <RequireRole role="ADMIN">
                  <AdminChat />
                </RequireRole>
              }
          />

        </Routes>
      </>
  );
}
