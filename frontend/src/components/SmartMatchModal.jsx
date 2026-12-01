import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import { Sparkles, ArrowRight, ShieldCheck, Tag, MapPin, Calendar, ExternalLink, X, Cpu } from 'lucide-react';

export const SmartMatchModal = ({ item, onClose, onSelectCandidate }) => {
  const [matches, setMatches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchMatches = async () => {
      try {
        setLoading(true);
        const data = await api.getMatchesForItem(item.id);
        setMatches(data);
      } catch (err) {
        setError('Failed to calculate candidate matches');
      } finally {
        setLoading(false);
      }
    };
    fetchMatches();
  }, [item.id]);

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-md">
      <div className="bg-[#0b1120] border border-slate-800 rounded-3xl w-full max-w-2xl max-h-[90vh] overflow-y-auto p-6 md:p-8 shadow-2xl relative">
        <button
          onClick={onClose}
          className="absolute top-5 right-5 text-slate-400 hover:text-slate-200 text-sm font-bold w-8 h-8 rounded-full bg-slate-800/80 hover:bg-slate-700 flex items-center justify-center transition"
        >
          <X className="w-4 h-4" />
        </button>

        <div className="flex items-center gap-2 text-cyan-400 mb-1.5">
          <div className="p-1.5 rounded-lg bg-cyan-500/10 border border-cyan-500/20">
            <Cpu className="w-5 h-5 text-cyan-400" />
          </div>
          <div>
            <h2 className="text-xl font-bold text-white tracking-tight">Smart Match Neural Telemetry</h2>
            <p className="text-[11px] text-slate-400">Contextual text similarity & spatial correlation</p>
          </div>
        </div>

        <p className="text-xs text-slate-400 mb-5 mt-2">
          Cross-referencing <span className="text-indigo-400 font-semibold">"{item.title}"</span> with opposing{' '}
          <span className="font-semibold text-slate-300">{item.type === 'LOST' ? 'FOUND' : 'LOST'}</span> posts across campus.
        </p>

        {loading ? (
          <div className="py-14 flex flex-col items-center justify-center text-slate-400 gap-3">
            <div className="w-8 h-8 border-2 border-cyan-500 border-t-transparent rounded-full animate-spin"></div>
            <span className="text-xs font-mono text-cyan-300/80">Scanning database records & running match weights...</span>
          </div>
        ) : error ? (
          <div className="p-4 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs">
            {error}
          </div>
        ) : matches.length === 0 ? (
          <div className="py-12 text-center text-slate-400 border border-dashed border-slate-800 rounded-2xl p-6 bg-slate-900/30">
            <Sparkles className="w-8 h-8 text-slate-600 mx-auto mb-2" />
            <p className="text-sm font-semibold text-slate-300">No high-confidence matches detected yet</p>
            <p className="text-xs text-slate-500 mt-1 max-w-sm mx-auto">
              Our automated matching pipeline continuously monitors newly reported items and will trigger an in-app alert when a match is found.
            </p>
          </div>
        ) : (
          <div className="space-y-3.5">
            {matches.map((match, idx) => (
              <div
                key={idx}
                className="bg-slate-900/70 border border-slate-800 hover:border-cyan-500/40 rounded-2xl p-4 transition duration-200 flex flex-col sm:flex-row gap-4 items-start sm:items-center justify-between"
              >
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2 mb-1.5">
                    <span className="px-2.5 py-0.5 rounded-md text-[11px] font-bold bg-cyan-950 text-cyan-300 border border-cyan-800/80 font-mono">
                      {Math.round(match.matchScore)}% Match
                    </span>
                    <span className="text-[11px] text-slate-400 font-semibold uppercase">{match.item.type}</span>
                    <span className="text-[11px] text-indigo-400">{match.item.category}</span>
                  </div>

                  <h4 className="font-bold text-white text-sm truncate">{match.item.title}</h4>
                  <p className="text-xs text-slate-400 line-clamp-2 mt-1">{match.item.description}</p>

                  <div className="mt-2.5 p-2 rounded-lg bg-[#070b14] border border-slate-800 text-[11px] text-emerald-400 font-mono">
                    <span className="text-slate-400">Match Factor: </span>
                    {match.matchReason}
                  </div>

                  <div className="flex items-center gap-4 text-[11px] text-slate-400 mt-2">
                    <div className="flex items-center gap-1 truncate">
                      <MapPin className="w-3 h-3 text-slate-500 shrink-0" />
                      <span className="truncate">{match.item.location}</span>
                    </div>
                    <div className="flex items-center gap-1 shrink-0">
                      <Calendar className="w-3 h-3 text-slate-500" />
                      <span>{match.item.incidentDate}</span>
                    </div>
                  </div>
                </div>

                <button
                  onClick={() => {
                    onClose();
                    onSelectCandidate(match.item);
                  }}
                  className="w-full sm:w-auto shrink-0 py-2.5 px-4 rounded-xl bg-gradient-to-r from-cyan-600 via-indigo-600 to-blue-600 hover:from-cyan-500 hover:to-blue-500 text-white text-xs font-semibold flex items-center justify-center gap-1.5 shadow-md shadow-cyan-600/20 transition"
                >
                  <span>Review Candidate</span>
                  <ArrowRight className="w-3.5 h-3.5" />
                </button>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
