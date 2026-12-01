import React, { useState } from 'react';
import {
  Search,
  MapPin,
  Calendar,
  Tag,
  CheckCircle2,
  AlertCircle,
  GitCompare,
  HandHeart,
  Eye,
  Clock,
  Sparkles,
  ArrowUpRight
} from 'lucide-react';

export const ItemCard = ({ item, onViewDetails, onFindMatches, onClaim, user }) => {
  const [imageError, setImageError] = useState(false);
  const isLost = item.type === 'LOST';
  const isRecovered = item.status === 'RECOVERED';
  const isClosed = item.status === 'CLOSED';
  const isClaimPending = item.status === 'CLAIM_PENDING';
  const isOpen = item.status === 'OPEN';

  // Check if current logged-in user is the reporter of this item
  const currentUserId = user?.id != null ? String(user.id) : null;
  const reporterId = item?.reporterId != null ? String(item.reporterId) : null;
  const isOwner = Boolean(
    currentUserId && reporterId && currentUserId === reporterId
  ) || Boolean(
    user?.username && item?.reporterName && user.username.toLowerCase() === item.reporterName.toLowerCase()
  ) || Boolean(
    user?.email && item?.reporterEmail && user.email.toLowerCase() === item.reporterEmail.toLowerCase()
  );

  // Claim button is shown on eligible FOUND items when logged-in user is not the reporter, item is still open,
  // and physical intake has been confirmed by administration (custodyStatus === 'IN_STORAGE')
  const isReceived = item.custodyStatus === 'IN_STORAGE';
  const isClaimable = item.type === 'FOUND' && isOpen && !isRecovered && !isClosed && !isOwner && Boolean(user) && isReceived;

  return (
    <div className="group relative bg-[#0d1424]/90 border border-slate-800/80 hover:border-indigo-500/40 rounded-2xl p-4 md:p-5 flex flex-col justify-between transition-all duration-300 hover:shadow-xl hover:shadow-indigo-600/10 hover:-translate-y-1 backdrop-blur-md">
      {/* Subtle top gradient accent on hover */}
      <div className="absolute inset-x-0 -top-px h-px bg-gradient-to-r from-transparent via-indigo-500/0 to-transparent group-hover:via-indigo-500/70 transition-all duration-300 rounded-t-2xl" />

      <div>
        {/* Header badges */}
        <div className="flex items-center justify-between gap-2 mb-3">
          <div className="flex items-center gap-1.5">
            <span
              className={`px-2.5 py-1 text-[11px] font-bold rounded-lg uppercase tracking-wider flex items-center gap-1 ${
                isLost
                  ? 'bg-rose-500/10 text-rose-400 border border-rose-500/25'
                  : 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/25'
              }`}
            >
              <span className={`w-1.5 h-1.5 rounded-full ${isLost ? 'bg-rose-400' : 'bg-emerald-400'}`}></span>
              {item.type}
            </span>

            <span className="text-[11px] font-medium text-indigo-400/90 bg-indigo-500/10 border border-indigo-500/20 px-2 py-0.5 rounded-md flex items-center gap-1">
              <Tag className="w-3 h-3" />
              {item.category}
            </span>
          </div>

          <div className="flex items-center gap-1.5">
            {item.type === 'FOUND' && !isRecovered && !isReceived && (
              <span className="px-1.5 py-0.5 text-[9px] font-semibold rounded bg-amber-950/80 text-amber-300 border border-amber-700/60" title="Awaiting admin physical intake into security custody">
                Awaiting Intake
              </span>
            )}
            <span
              className={`px-2 py-0.5 text-[10px] font-semibold rounded-md border ${
                isRecovered
                  ? 'bg-emerald-950/70 text-emerald-300 border-emerald-700/60'
                  : isClaimPending
                  ? 'bg-amber-950/70 text-amber-300 border-amber-700/60'
                  : 'bg-slate-800/80 text-slate-300 border-slate-700/60'
              }`}
            >
              {isRecovered ? 'Resolved' : isClaimPending ? 'Under Review' : 'Active'}
            </span>
          </div>
        </div>

        {/* Image preview with fallback placeholder styling */}
        {item.imageUrl && !imageError && (
          <div className="mb-3.5 h-44 rounded-xl overflow-hidden bg-slate-950/80 border border-slate-800 relative group-hover:border-slate-700 transition">
            <img
              src={item.imageUrl}
              alt={item.title}
              className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
              onError={() => setImageError(true)}
              loading="lazy"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-[#0d1424]/80 via-transparent to-transparent opacity-0 group-hover:opacity-100 transition-opacity" />
          </div>
        )}

        {/* Title & Description */}
        <div className="space-y-1.5 mb-3.5">
          <h3 className="font-bold text-slate-100 text-base group-hover:text-indigo-300 transition-colors line-clamp-1 flex items-center justify-between">
            <span className="truncate">{item.title}</span>
            <ArrowUpRight className="w-4 h-4 text-slate-600 group-hover:text-indigo-400 opacity-0 group-hover:opacity-100 transition-all shrink-0 ml-1.5" />
          </h3>
          <p className="text-slate-400 text-xs line-clamp-2 leading-relaxed">
            {item.description}
          </p>
        </div>

        {/* Location & Incident Date info */}
        <div className="space-y-1.5 py-2.5 px-3 rounded-xl bg-slate-900/60 border border-slate-800/70 text-xs text-slate-400 mb-3">
          <div className="flex items-center gap-2">
            <MapPin className="w-3.5 h-3.5 text-indigo-400 shrink-0" />
            <span className="truncate font-medium text-slate-300">{item.location}</span>
          </div>
          <div className="flex items-center justify-between text-[11px] text-slate-400 pt-1 border-t border-slate-800/50">
            <div className="flex items-center gap-1.5">
              <Calendar className="w-3 h-3 text-slate-500" />
              <span>{item.incidentDate}</span>
            </div>
            {item.reporterName && (
              <span className="text-slate-500 text-[10px] truncate max-w-[120px]">
                by {item.reporterName}
              </span>
            )}
          </div>
        </div>
      </div>

      {/* Action Buttons */}
      <div className="pt-2 flex items-center gap-2">
        <button
          onClick={() => onViewDetails(item)}
          className="flex-1 py-2 px-3 bg-slate-800/80 hover:bg-slate-700 border border-slate-700/60 hover:border-slate-600 text-slate-200 text-xs font-semibold rounded-xl flex items-center justify-center gap-1.5 transition"
        >
          <Eye className="w-3.5 h-3.5 text-slate-400" />
          <span>Details</span>
        </button>

        <button
          onClick={() => onFindMatches(item)}
          className="py-2 px-3 bg-indigo-950/60 hover:bg-indigo-900/80 border border-indigo-700/40 hover:border-indigo-600/70 text-indigo-300 text-xs font-semibold rounded-xl flex items-center gap-1.5 transition shadow-sm"
          title="Smart Match with opposing reports"
        >
          <GitCompare className="w-3.5 h-3.5 text-cyan-400" />
          <span className="hidden sm:inline">Matches</span>
        </button>

        {isClaimable && (
          <button
            onClick={() => onClaim(item)}
            className="py-2 px-3 bg-emerald-950/60 hover:bg-emerald-900/80 border border-emerald-700/40 hover:border-emerald-600/70 text-emerald-300 text-xs font-semibold rounded-xl flex items-center gap-1.5 transition shadow-sm"
            title="Claim this found item"
          >
            <HandHeart className="w-3.5 h-3.5 text-emerald-400" />
            <span>Claim</span>
          </button>
        )}
      </div>
    </div>
  );
};
