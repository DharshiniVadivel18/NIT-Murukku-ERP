import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../hooks/useAuth'
import { useToast } from '../../hooks/useToast'
import { Lock, User } from 'lucide-react'

export const LoginPage = () => {
  const [username, setUsername] = useState('owner')
  const [password, setPassword] = useState('Test@1234')
  const [loading, setLoading] = useState(false)
  const { login } = useAuth()
  const { addToast } = useToast()
  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      await login(username, password)
      addToast('Signed in successfully', 'success')
      navigate('/dashboard')
    } catch (err) {
      addToast(err.response?.data?.message || 'Login failed. Check credentials.', 'error')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen bg-slate-900 flex flex-col justify-center py-12 sm:px-6 lg:px-8 bg-radial from-slate-900 via-slate-950 to-black">
      <div className="sm:mx-auto sm:w-full sm:max-w-md text-center">
        <div className="inline-flex w-12 h-12 rounded-xl bg-primary text-white font-black text-2xl items-center justify-center shadow-lg shadow-primary/30">
          M
        </div>
        <h2 className="mt-4 text-2xl font-bold tracking-tight text-white">Sri Lakshmi Murukku ERP</h2>
        <p className="mt-1 text-xs text-slate-400">Order-to-Audit Management Platform · NIT Tiruchirappalli</p>
      </div>

      <div className="mt-8 sm:mx-auto sm:w-full sm:max-w-md">
        <div className="bg-card py-8 px-6 shadow-modal rounded-xl sm:px-10 border border-slate-800 bg-slate-900/90 backdrop-blur-md">
          <form className="space-y-4" onSubmit={handleSubmit}>
            <div>
              <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wide">Username</label>
              <div className="mt-1.5 relative">
                <input
                  type="text"
                  required
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  className="w-full px-3 py-2 pl-9 rounded-md bg-slate-800 border border-slate-700 text-white placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
                  placeholder="e.g. owner or factory_admin"
                />
                <User className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wide">Password</label>
              <div className="mt-1.5 relative">
                <input
                  type="password"
                  required
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="w-full px-3 py-2 pl-9 rounded-md bg-slate-800 border border-slate-700 text-white placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
                />
                <Lock className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
              </div>
            </div>

            <button
              type="submit"
              disabled={loading}
              className="w-full mt-4 flex justify-center py-2.5 px-4 border border-transparent rounded-md shadow-sm text-sm font-semibold text-white bg-primary hover:bg-primary-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary transition-all disabled:opacity-50"
            >
              {loading ? 'Authenticating...' : 'Sign In to Portal'}
            </button>
          </form>

          {/* Preset logins bar */}
          <div className="mt-6 pt-6 border-t border-slate-800">
            <p className="text-2xs text-slate-400 text-center font-medium mb-3">QUICK ROLES (PASSWORD: Test@1234):</p>
            <div className="grid grid-cols-3 gap-2">
              {['owner', 'factory_admin', 'salesman_a', 'supervisor', 'accountant'].map((u) => (
                <button
                  key={u}
                  type="button"
                  onClick={() => setUsername(u)}
                  className="px-2 py-1 bg-slate-800 hover:bg-slate-700 text-slate-300 text-2xs rounded border border-slate-700 font-mono transition-colors"
                >
                  {u}
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
