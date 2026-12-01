import React from 'react';
import {
  Search,
  PlusCircle,
  ClipboardList,
  Bell,
  ShieldAlert,
  LogOut,
  LogIn,
  Sparkles,
  Layers,
  ChevronRight,
  X
} from 'lucide-react';

export const Sidebar = ({
  currentView,
  setCurrentView,
  user,
  onLogout,
  unreadCount,
  openLoginModal,
  mobileOpen,
  setMobileOpen
}) => {
  const navItems = [
    {
      id: 'explore',
      label: 'Search & Feed',
      sublabel: 'Live campus catalog',
      icon: Search,
      badge: null,
      requiresAuth: false
    },
    {
      id: 'report',
      label: 'Report Item',
      sublabel: 'Lost or found listing',
      icon: PlusCircle,
      accent: 'text-indigo-400',
      badge: 'New',
      requiresAuth: true
    },
    {
      id: 'my-items',
      label: 'My Reports',
      sublabel: 'Manage active posts',
      icon: Layers,
      accent: 'text-cyan-400',
      badge: null,
      requiresAuth: true
    },
    {
      id: 'my-claims',
      label: 'Claim Requests',
      sublabel: 'Verification tracking',
      icon: ClipboardList,
      accent: 'text-amber-400',
      badge: null,
      requiresAuth: true
    },
    {
      id: 'notifications',
      label: 'Alerts & Activity',
      sublabel: 'Matching & resolution',
      icon: Bell,
      accent: 'text-rose-400',
      badge: unreadCount > 0 ? unreadCount : null,
      badgeColor: 'bg-rose-500 text-white animate-pulse',
      requiresAuth: true
    }
  ];

  const handleNavClick = (viewId) => {
    if (setMobileOpen) setMobileOpen(false);
    setCurrentView(viewId);
  };

  return (
    <>
      {/* Mobile backdrop overlay */}
      {mobileOpen && (
        <div
          onClick={() => setMobileOpen(false)}
          className="fixed inset-0 bg-black/60 backdrop-blur-sm z-40 lg:hidden transition-opacity"
        />
      )}

      <aside className={`
        fixed lg:sticky top-0 left-0 z-50 h-screen w-72
        bg-[#090e1c]/95 lg:bg-[#080d1a]/85 backdrop-blur-xl
        border-r border-slate-800/80 flex flex-col justify-between
        shrink-0 select-none transition-transform duration-300 ease-out
        ${mobileOpen ? 'translate-x-0 shadow-2xl' : '-translate-x-full lg:translate-x-0'}
      `}>
        <div className="flex flex-col h-full overflow-hidden">
          {/* Brand Header */}
          <div className="p-5 flex items-center justify-between border-b border-slate-800/80">
            <div className="flex items-center gap-3">
              <div className="relative flex items-center justify-center">
                <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-indigo-600 via-indigo-500 to-cyan-400 flex items-center justify-center shadow-lg shadow-indigo-600/30">
                  <Sparkles className="w-5 h-5 text-white" />
                </div>
                <span className="absolute -top-1 -right-1 w-2.5 h-2.5 bg-emerald-400 border-2 border-[#090e1c] rounded-full animate-ping"></span>
                <span className="absolute -top-1 -right-1 w-2.5 h-2.5 bg-emerald-400 border-2 border-[#090e1c] rounded-full"></span>
              </div>
              <div>
                <div className="flex items-center gap-1.5">
                  <h1 className="font-extrabold text-base tracking-tight text-white">CampusFind</h1>
                  <span className="text-[10px] font-bold px-1.5 py-0.5 rounded-md bg-indigo-500/15 border border-indigo-500/30 text-indigo-300">
                    PRO
                  </span>
                </div>
                <div className="flex items-center gap-1 mt-0.5">
                  <span className="w-1.5 h-1.5 rounded-full bg-cyan-400"></span>
                  <span className="text-[11px] font-medium text-slate-400 tracking-wide">University Grid</span>
                </div>
              </div>
            </div>

            {/* Mobile close button */}
            <button
              onClick={() => setMobileOpen(false)}
              className="lg:hidden p-1.5 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800 transition"
              aria-label="Close sidebar"
            >
              <X className="w-5 h-5" />
            </button>
          </div>

          {/* Navigation Links */}
          <div className="flex-1 overflow-y-auto px-3.5 py-4 space-y-1">
            <div className="px-3 pb-2 text-[10px] font-bold uppercase tracking-wider text-slate-500">
              Workspace Platform
            </div>

            {navItems.map((item) => {
              if (item.requiresAuth && !user) return null;
              const Icon = item.icon;
              const isActive = currentView === item.id;

              return (
                <button
                  key={item.id}
                  onClick={() => handleNavClick(item.id)}
                  className={`w-full group flex items-center justify-between px-3.5 py-2.5 rounded-xl font-medium text-xs transition-all duration-200 text-left ${
                    isActive
                      ? 'bg-gradient-to-r from-indigo-600/90 to-indigo-500/80 text-white shadow-md shadow-indigo-600/25 border border-indigo-400/30'
                      : 'text-slate-400 hover:text-slate-100 hover:bg-slate-800/50 border border-transparent'
                  }`}
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <div className={`p-1.5 rounded-lg transition-colors ${
                      isActive
                        ? 'bg-white/15 text-white'
                        : 'bg-slate-800/80 text-slate-400 group-hover:text-indigo-400 group-hover:bg-slate-800'
                    }`}>
                      <Icon className="w-4 h-4 shrink-0" />
                    </div>
                    <div className="truncate">
                      <div className="truncate font-semibold leading-tight">{item.label}</div>
                      <div className={`text-[10px] truncate ${isActive ? 'text-indigo-200' : 'text-slate-500 group-hover:text-slate-400'}`}>
                        {item.sublabel}
                      </div>
                    </div>
                  </div>

                  {item.badge && (
                    <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full shrink-0 ml-2 ${
                      item.badgeColor || 'bg-indigo-500/20 text-indigo-300 border border-indigo-500/30'
                    }`}>
                      {item.badge}
                    </span>
                  )}
                </button>
              );
            })}

            {/* Admin section for ROLE_ADMIN */}
            {user && user.role === 'ROLE_ADMIN' && (
              <div className="pt-4 mt-3 border-t border-slate-800/80 space-y-1">
                <div className="px-3 pb-1 text-[10px] font-bold uppercase tracking-wider text-purple-400 flex items-center justify-between">
                  <span>Governance</span>
                  <span className="text-[9px] px-1.5 py-0.2 bg-purple-950/80 border border-purple-800 text-purple-300 rounded font-mono">
                    ROOT
                  </span>
                </div>
                <button
                  onClick={() => handleNavClick('admin')}
                  className={`w-full flex items-center justify-between px-3.5 py-2.5 rounded-xl font-medium text-xs transition-all duration-200 ${
                    currentView === 'admin'
                      ? 'bg-gradient-to-r from-purple-600 to-indigo-600 text-white shadow-md shadow-purple-600/25 border border-purple-400/30'
                      : 'text-purple-300/90 hover:text-white hover:bg-purple-950/30 border border-purple-900/30'
                  }`}
                >
                  <div className="flex items-center gap-3">
                    <div className="p-1.5 rounded-lg bg-purple-900/40 text-purple-300">
                      <ShieldAlert className="w-4 h-4" />
                    </div>
                    <div className="text-left">
                      <div className="font-semibold leading-tight">Admin Console</div>
                      <div className="text-[10px] text-purple-300/60">Telemetry & Claims</div>
                    </div>
                  </div>
                  <ChevronRight className="w-3.5 h-3.5 opacity-60" />
                </button>
              </div>
            )}
          </div>

          {/* System status pill */}
          <div className="px-4 py-2 mx-3.5 mb-2 rounded-xl bg-slate-900/60 border border-slate-800/80 flex items-center justify-between text-[11px] text-slate-400">
            <div className="flex items-center gap-2">
              <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse"></span>
              <span className="font-medium text-slate-300">Backend API</span>
            </div>
            <span className="font-mono text-[10px] text-slate-500">v2.4 Online</span>
          </div>

          {/* User profile / Auth footer */}
          <div className="p-3.5 border-t border-slate-800/80 bg-[#070b14]/70">
            {user ? (
              <div className="p-2.5 rounded-xl bg-slate-900/90 border border-slate-800 flex items-center justify-between gap-2 shadow-inner">
                <div className="flex items-center gap-2.5 min-w-0">
                  <div className="w-8 h-8 rounded-lg bg-gradient-to-tr from-indigo-500 to-cyan-500 flex items-center justify-center text-white font-bold text-xs shrink-0 shadow-sm">
                    {user.fullName ? user.fullName[0].toUpperCase() : 'U'}
                  </div>
                  <div className="min-w-0">
                    <div className="text-xs font-semibold text-slate-200 truncate">{user.fullName}</div>
                    <div className="text-[10px] text-slate-400 flex items-center gap-1 font-mono">
                      <span>{user.role === 'ROLE_ADMIN' ? 'ðŸ›¡ï¸ Admin' : 'ðŸŽ“ Student'}</span>
                      <span className="text-slate-600">â€¢</span>
                      <span className="truncate max-w-[80px]">@{user.username}</span>
                    </div>
                  </div>
                </div>
                <button
                  onClick={onLogout}
                  title="Sign out"
                  className="p-1.5 text-slate-400 hover:text-rose-400 hover:bg-slate-800 rounded-lg transition shrink-0"
                >
                  <LogOut className="w-4 h-4" />
                </button>
              </div>
            ) : (
              <button
                onClick={() => {
                  if (setMobileOpen) setMobileOpen(false);
                  openLoginModal();
                }}
                className="w-full py-2.5 px-3.5 rounded-xl font-semibold text-xs bg-gradient-to-r from-indigo-600 via-indigo-500 to-blue-600 text-white hover:from-indigo-500 hover:to-blue-500 shadow-md shadow-indigo-600/25 flex items-center justify-center gap-2 transition duration-200 border border-indigo-400/20"
              >
                <LogIn className="w-4 h-4" />
                <span>Sign In / Register</span>
              </button>
            )}
          </div>
        </div>
      </aside>
    </>
  );
};
