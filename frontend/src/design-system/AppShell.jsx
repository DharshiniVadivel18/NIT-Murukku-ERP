import React, { useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import {
  LayoutDashboard,
  ShoppingCart,
  Factory,
  PackageCheck,
  Receipt,
  CircleDollarSign,
  BarChart3,
  Users,
  LogOut,
  Bell,
  Menu,
  X,
  Layers,
} from 'lucide-react'
import { useAuth } from '../hooks/useAuth'

export const AppShell = () => {
  const { user, logout, hasRole } = useAuth()
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const navigate = useNavigate()

  const navItems = [
    { label: 'Dashboard', to: '/dashboard', icon: LayoutDashboard },
    { label: 'Orders', to: '/orders', icon: ShoppingCart },
    { label: 'Invoices', to: '/invoices', icon: Receipt },
    { label: 'Inventory', to: '/inventory', icon: Layers },
    { label: 'Production', to: '/production', icon: Factory },
    { label: 'Receivables', to: '/payments', icon: CircleDollarSign },
    { label: 'Reports', to: '/reports', icon: BarChart3 },
    ...(hasRole('ROLE_OWNER') ? [{ label: 'Users', to: '/users', icon: Users }] : []),
  ]

  return (
    <div className="min-h-screen bg-app flex flex-col lg:flex-row">
      {/* Mobile Top Header */}
      <header className="lg:hidden bg-card border-b border-border px-4 py-3 flex items-center justify-between sticky top-0 z-40">
        <div className="flex items-center gap-2">
          <div className="w-7 h-7 rounded-md bg-primary flex items-center justify-center text-white font-bold text-sm">
            M
          </div>
          <span className="font-bold text-slate-900 text-sm tracking-tight">Murukku ERP</span>
        </div>
        <button
          onClick={() => setSidebarOpen(!sidebarOpen)}
          className="p-1.5 text-slate-600 hover:bg-slate-100 rounded-md"
        >
          {sidebarOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
        </button>
      </header>

      {/* Sidebar Navigation */}
      <aside
        className={`fixed inset-y-0 left-0 z-50 w-64 bg-card border-r border-border flex flex-col transition-transform duration-200 lg:static lg:translate-x-0 ${
          sidebarOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="p-5 border-b border-border flex items-center gap-3">
          <div className="w-8 h-8 rounded-lg bg-primary-600 flex items-center justify-center text-white font-bold shadow-sm">
            M
          </div>
          <div>
            <div className="font-bold text-slate-900 text-sm leading-tight">Sri Lakshmi Murukku</div>
            <div className="text-2xs text-slate-400 font-medium tracking-wide">NIT TRICHY EDITION</div>
          </div>
        </div>

        <nav className="flex-1 p-4 space-y-1 overflow-y-auto">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              onClick={() => setSidebarOpen(false)}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2 rounded-md text-sm font-medium transition-colors ${
                  isActive
                    ? 'bg-primary-50 text-primary-700 font-semibold shadow-xs'
                    : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'
                }`
              }
            >
              <item.icon className="w-4 h-4 opacity-80" />
              {item.label}
            </NavLink>
          ))}
        </nav>

        {/* User profile & Logout */}
        <div className="p-4 border-t border-border bg-slate-50/50">
          <div className="flex items-center justify-between mb-3">
            <div>
              <div className="text-xs font-semibold text-slate-800">{user?.fullName || user?.username}</div>
              <div className="text-2xs text-slate-500 font-medium">
                {user?.roles?.[0]?.replace('ROLE_', '') || 'STAFF'}
              </div>
            </div>
            <button
              onClick={logout}
              title="Logout"
              className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded transition-colors"
            >
              <LogOut className="w-4 h-4" />
            </button>
          </div>
        </div>
      </aside>

      {/* Main Content Area */}
      <main className="flex-1 flex flex-col min-w-0 overflow-y-auto">
        {/* Desktop Topbar */}
        <div className="hidden lg:flex items-center justify-between h-14 px-8 border-b border-border bg-card">
          <div className="flex items-center gap-3">
            <span className="inline-flex items-center px-2 py-0.5 rounded text-2xs font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200">
              FY 2026-27 Active
            </span>
            <span className="text-xs text-slate-400">| GSTIN: 33AABCS1234N1Z5</span>
          </div>
          <div className="flex items-center gap-4">
            <div className="text-xs text-slate-500">
              Logged in as <span className="font-semibold text-slate-800">{user?.fullName}</span>
            </div>
          </div>
        </div>

        <div className="p-4 sm:p-6 lg:p-8 flex-1">
          <Outlet />
        </div>
      </main>
    </div>
  )
}
