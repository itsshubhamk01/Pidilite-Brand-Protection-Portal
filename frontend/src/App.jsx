import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import ProfilePage from "./pages/ProfilePage";
import CaseListPage from './pages/CaseListPage';
import CaseDetailPage from './pages/CaseDetailPage';
import CreateCasePage from './pages/CreateCasePage';
import NotificationsPage from './pages/NotificationsPage';
import ReportsPage from './pages/ReportsPage';
import ChatbotPage from './pages/ChatbotPage';
import UsersPage from './pages/admin/UsersPage';
import MasterDataPage from './pages/admin/MasterDataPage';
import {WorkflowConfigPage,IntegrationsPage,SettingsPage} from './pages/admin/ConfigurationPage';
import AuditLogsPage from './pages/admin/AuditLogsPage';
import DelegationsPage from './pages/admin/DelegationsPage';
import DatabaseExplorerPage from './pages/admin/DatabaseExplorerPage';

const Super=({children})=><ProtectedRoute allowedRoles={['SUPER_ADMIN']}>{children}</ProtectedRoute>;
export default function App(){return <AuthProvider><BrowserRouter><Routes>
<Route path="/login" element={<LoginPage/>}/>
<Route path="/dashboard" element={<ProtectedRoute><DashboardPage/></ProtectedRoute>}/>
<Route path="/profile" element={<ProtectedRoute><ProfilePage/></ProtectedRoute>}/>
<Route path="/cases" element={<ProtectedRoute><CaseListPage/></ProtectedRoute>}/>
<Route path="/cases/new" element={<ProtectedRoute><CreateCasePage/></ProtectedRoute>}/>
<Route path="/cases/:id" element={<ProtectedRoute><CaseDetailPage/></ProtectedRoute>}/>
<Route path="/notifications" element={<ProtectedRoute><NotificationsPage/></ProtectedRoute>}/>
<Route path="/reports" element={<ProtectedRoute><ReportsPage/></ProtectedRoute>}/>
<Route path="/assistant" element={<ProtectedRoute><ChatbotPage/></ProtectedRoute>}/>
<Route path="/admin/users" element={<Super><UsersPage/></Super>}/>
<Route path="/admin/master-data" element={<Super><MasterDataPage/></Super>}/>
<Route path="/admin/workflow" element={<Super><WorkflowConfigPage/></Super>}/>
<Route path="/admin/integrations" element={<Super><IntegrationsPage/></Super>}/>
<Route path="/admin/audit" element={<Super><AuditLogsPage/></Super>}/>
<Route path="/admin/delegations" element={<Super><DelegationsPage/></Super>}/>
<Route path="/admin/database" element={<Super><DatabaseExplorerPage/></Super>}/>
<Route path="/admin/settings" element={<Super><SettingsPage/></Super>}/>
<Route path="*" element={<Navigate to="/dashboard" replace/>}/>
</Routes></BrowserRouter></AuthProvider>}
