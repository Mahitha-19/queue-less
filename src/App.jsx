import { Routes, Route, Navigate } from 'react-router-dom';
import Navbar from './components/Navbar';
import ProtectedRoute from './components/ProtectedRoute';
import Home from './pages/Home';
import Clinics from './pages/Clinics';
import PatientAuth from './pages/patient/PatientAuth';
import MyQueue from './pages/patient/MyQueue';
import History from './pages/patient/History';
import OwnerLogin from './pages/owner/OwnerLogin';
import RegisterClinic from './pages/owner/RegisterClinic';
import Dashboard from './pages/owner/Dashboard';

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/clinics" element={<Clinics />} />
          <Route path="/patient/login" element={<PatientAuth />} />
          <Route path="/owner/login" element={<OwnerLogin />} />
          <Route path="/owner/register" element={<RegisterClinic />} />

          <Route path="/my-queue" element={<ProtectedRoute role="PATIENT"><MyQueue /></ProtectedRoute>} />
          <Route path="/history" element={<ProtectedRoute role="PATIENT"><History /></ProtectedRoute>} />
          <Route path="/owner/dashboard" element={<ProtectedRoute role="CLINIC_OWNER"><Dashboard /></ProtectedRoute>} />

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
      <footer className="footer">© 2026 QueueLess · Smart Clinic Queue Management</footer>
    </>
  );
}