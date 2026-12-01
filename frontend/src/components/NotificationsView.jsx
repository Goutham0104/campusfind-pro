import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import { Bell, Check, CheckCheck, Clock, Sparkles, AlertCircle, Inbox } from 'lucide-react';

export const NotificationsView = ({ onRefreshCount }) => {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadNotifications = async () => {
    try {
      setLoading(true);
      const data = await api.getNotifications();
      setNotifications(data);
      if (onRefreshCount) onRefreshCount();
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadNotifications();
  }, []);

  const handleMarkRead = async (id) => {
    await api.markNotificationRead(id);
    loadNotifications();
  };

  const handleMarkAllRead = async () => {
    await api.markAllNotificationsRead();
    loadNotifications();
  };

  return (
    <div className="space-y-5 max-w-4xl mx-auto">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pb-4 border-b border-slate-800">
        <div>
          <h2 className="text-xl sm:text-2xl font-bold text-white flex items-center gap-2.5 tracking-tight">
            <div className="p-1.5 rounded-lg bg-rose-500/10 border border-rose-500/20">
              <Bell className="w-5 h-5 text-rose-400" />
            </div>
            Activity & Notifications
          </h2>
          <p className="text-xs text-slate-400 mt-1">Smart match discoveries, claim reviews, and system alerts</p>
        </div>

        {notifications.length > 0 && (
          <button
            onClick={handleMarkAllRead}
            className="self-start sm:self-auto py-2 px-3.5 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-800 text-slate-300 text-xs font-semibold flex items-center gap-1.5 transition shadow-sm"
          >
            <CheckCheck className="w-3.5 h-3.5 text-cyan-400" />
            <span>Mark All as Read</span>
          </button>
        )}
      </div>

      {loading ? (
        <div className="py-20 flex flex-col items-center justify-center text-slate-400 gap-3">
          <div className="w-8 h-8 border-2 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
          <span className="text-xs">Fetching alerts...</span>
        </div>
      ) : notifications.length === 0 ? (
        <div className="py-16 text-center text-slate-500 border border-dashed border-slate-800/80 rounded-3xl p-8 bg-slate-900/30">
          <Inbox className="w-10 h-10 text-slate-700 mx-auto mb-2.5" />
          <p className="text-sm font-semibold text-slate-300">Your notification inbox is clear</p>
          <p className="text-xs text-slate-500 mt-1 max-w-sm mx-auto">
            You will automatically receive alerts here whenever someone posts a matching item or reviews your claim.
          </p>
        </div>
      ) : (
        <div className="space-y-3">
          {notifications.map((n) => (
            <div
              key={n.id}
              className={`p-4 md:p-5 rounded-2xl border transition-all duration-200 flex items-start justify-between gap-4 ${
                n.read
                  ? 'bg-slate-900/40 border-slate-800/80 text-slate-400'
                  : 'bg-[#0d1424] border-indigo-500/40 text-slate-200 shadow-md shadow-indigo-950/30'
              }`}
            >
              <div className="flex-1 min-w-0">
                <div className="flex flex-wrap items-center gap-2 mb-1.5">
                  <span
                    className={`px-2.5 py-0.5 rounded-md text-[10px] font-bold ${
                      n.type === 'MATCH_ALERT'
                        ? 'bg-cyan-950/80 text-cyan-300 border border-cyan-800'
                        : n.type === 'CLAIM_STATUS'
                        ? 'bg-amber-950/80 text-amber-300 border border-amber-800'
                        : 'bg-emerald-950/80 text-emerald-300 border border-emerald-800'
                    }`}
                  >
                    {n.type || 'NOTIFICATION'}
                  </span>
                  {!n.read && (
                    <span className="w-2 h-2 rounded-full bg-rose-500 animate-pulse"></span>
                  )}
                  <span className="text-[11px] text-slate-500 font-mono">
                    {new Date(n.createdAt).toLocaleString()}
                  </span>
                </div>

                <h4 className="font-bold text-sm text-white">{n.title}</h4>
                <p className="text-xs text-slate-300 mt-1 leading-relaxed">{n.message}</p>
              </div>

              {!n.read && (
                <button
                  onClick={() => handleMarkRead(n.id)}
                  title="Mark as read"
                  className="p-2 rounded-xl bg-slate-800/80 hover:bg-slate-700 text-slate-300 hover:text-white transition shrink-0"
                >
                  <Check className="w-4 h-4" />
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
