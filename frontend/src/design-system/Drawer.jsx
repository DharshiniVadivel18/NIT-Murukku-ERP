import React from 'react'
import { X } from 'lucide-react'

export const Drawer = ({ isOpen, onClose, title, children }) => {
  if (!isOpen) return null

  return (
    <div className="fixed inset-0 z-50 overflow-hidden bg-slate-900/40 backdrop-blur-xs">
      <div className="absolute inset-y-0 right-0 max-w-full flex">
        <div className="w-screen max-w-md bg-card border-l border-border shadow-modal flex flex-col">
          <div className="px-6 py-4 border-b border-border flex items-center justify-between bg-slate-50">
            <h3 className="font-semibold text-slate-900 text-sm">{title}</h3>
            <button onClick={onClose} className="p-1 text-slate-400 hover:text-slate-600 rounded">
              <X className="w-5 h-5" />
            </button>
          </div>
          <div className="p-6 overflow-y-auto flex-1">{children}</div>
        </div>
      </div>
    </div>
  )
}
