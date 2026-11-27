import React from 'react'
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth } from './hooks/useAuth'
import { ToastProvider } from './hooks/useToast'
import { AppShell } from './design-system/AppShell'
import { LoginPage } from './pages/auth/LoginPage'
import { OwnerDashboard } from './pages/dashboard/OwnerDashboard'
import { OrdersInbox } from './pages/orders/OrdersInbox'
import { NewOrder } from './pages/orders/NewOrder'
import { InvoiceList } from './pages/invoices/InvoiceList'
import { InventoryPage } from './pages/inventory/InventoryPage'
import { ProductionList } from './pages/production/ProductionList'
import { ReportsCenter } from './pages/reports/ReportsCenter'
import { ReceivablesPage } from './pages/payments/ReceivablesPage'
import { UserManagement } from './pages/settings/UserManagement'

const ProtectedRoute = ({ children }) => {
  const { user, loading } = useAuth()
  if (loading) return null
  if (!user) return <Navigate to="/login" replace />
  return children
}

export function App() {
  return (
    <AuthProvider>
      <ToastProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route
              path="/"
              element={
                <ProtectedRoute>
                  <AppShell />
                </ProtectedRoute>
              }
            >
              <Route index element={<Navigate to="/dashboard" replace />} />
              <Route path="dashboard" element={<OwnerDashboard />} />
              <Route path="orders" element={<OrdersInbox />} />
              <Route path="orders/new" element={<NewOrder />} />
              <Route path="invoices" element={<InvoiceList />} />
              <Route path="inventory" element={<InventoryPage />} />
              <Route path="production" element={<ProductionList />} />
              <Route path="reports" element={<ReportsCenter />} />
              <Route path="payments" element={<ReceivablesPage />} />
              <Route path="users" element={<UserManagement />} />
            </Route>
            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </BrowserRouter>
      </ToastProvider>
    </AuthProvider>
  )
}

export default App
