import React, { useState, useEffect } from 'react';
import { useAuth } from './context/AuthContext';
import { api } from './services/api';
import { Sidebar } from './components/Sidebar';
import { ItemCard } from './components/ItemCard';
import { ReportItemModal } from './components/ReportItemModal';
import { ClaimModal } from './components/ClaimModal';
import { SmartMatchModal } from './components/SmartMatchModal';
import { ItemDetailModal } from './components/ItemDetailModal';
import { AuthModal } from './components/AuthModal';
import { AdminPanel } from './components/AdminPanel';
import { NotificationsView } from './components/NotificationsView';
import { MyClaimsView } from './components/MyClaimsView';
import {
  Search,
  PlusCircle,
  Sparkles,
  RefreshCw,
  ChevronLeft,
  ChevronRight,
  Menu
} from 'lucide-react';

const CATEGORIES = ['All', 'Electronics', 'ID Cards', 'Keys', 'Clothing', 'Wallets', 'Books', 'Accessories', 'Other'];

export default function App() {
  const { user, logout } = useAuth();
  const [currentView, setCurrentView] = useState('explore'); // explore, report, my-items, my-claims, notifications, admin
  const [unreadCount, setUnreadCount] = useState(0);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  // Filter & Search states
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedType, setSelectedType] = useState('ALL'); // ALL, LOST, FOUND
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [selectedStatus, setSelectedStatus] = useState('ALL'); // ALL, OPEN, CLAIM_PENDING, RECOVERED

  // Pagination & items
  const [items, setItems] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(false);

  // Modals
  const [showAuthModal, setShowAuthModal] = useState(false);
  const [showReportModal, setShowReportModal] = useState(false);
  const [activeClaimItem, setActiveClaimItem] = useState(null);
  const [activeMatchItem, setActiveMatchItem] = useState(null);
  const [activeDetailItem, setActiveDetailItem] = useState(null);

  const fetchItems = async () => {
    setLoading(true);
    try {
      if (currentView === 'my-items') {
        const myItems = await api.getMyItems();
        setItems(myItems);
        setTotalPages(1);
        setTotalElements(myItems.length);
      } else {
        const params = {
          page,
          size: 9,
          sortBy: 'createdAt',
          direction: 'desc'
        };
        if (searchQuery.trim()) params.query = searchQuery.trim();
        if (selectedType !== 'ALL') params.type = selectedType;
        if (selectedCategory !== 'All') params.category = selectedCategory;
        if (selectedStatus !== 'ALL') params.status = selectedStatus;

        const res = await api.getItems(params);
        setItems(res.content || []);
        setTotalPages(res.totalPages || 0);
        setTotalElements(res.totalElements || 0);
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const fetchUnreadCount = async () => {
    if (user) {
      try {
        const res = await api.getUnreadNotificationCount();
        setUnreadCount(res.unreadCount || 0);
      } catch (e) {}
    }
  };

  useEffect(() => {
    if (currentView === 'explore' || currentView === 'my-items') {
      fetchItems();
    }
  }, [currentView, page, selectedType, selectedCategory, selectedStatus]);

  useEffect(() => {
    fetchUnreadCount();
  }, [user]);

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    setPage(0);
    fetchItems();
  };

  return (
    <div className="flex min-h-screen bg-[#070b14] text-slate-100 font-sans antialiased bg-grid-pattern selection:bg-indigo-500 selection:text-white">
      {/* Sidebar Navigation */}
      <Sidebar
        currentView={currentView}
        setCurrentView={(view) => {
          if (view === 'report') {
            setShowReportModal(true);
          } else {
            setCurrentView(view);
          }
        }}
        user={user}
        onLogout={logout}
        unreadCount={unreadCount}
        openLoginModal={() => setShowAuthModal(true)}
        mobileOpen={mobileMenuOpen}
        setMobileOpen={setMobileMenuOpen}
      />

      {/* Main Content Area */}
      <main className="flex-1 flex flex-col min-w-0 h-screen overflow-y-auto">
        {/* Top Navigation Bar */}
        <header className="sticky top-0 z-30 bg-[#070b14]/90 backdrop-blur-md border-b border-slate-800/80 px-4 md:px-8 py-4">
          <div className="max-w-7xl mx-auto flex items-center justify-between gap-4">
            {/* Mobile Hamburger & Breadcrumb */}
            <div className="flex items-center gap-3 min-w-0">
              <button
                onClick={() => setMobileMenuOpen(true)}
                className="lg:hidden p-2 rounded-xl bg-slate-900 border border-slate-800 text-slate-300 hover:text-white transition"
                aria-label="Open navigation menu"
              >
                <Menu className="w-5 h-5" />
              </button>

              <div className="min-w-0">
                <div className="flex items-center gap-1.5 text-[11px] font-semibold text-slate-400">
                  <span className="text-indigo-400 font-mono">CAMPUSFIND</span>
                  <span>/</span>
                  <span className="text-slate-300 capitalize font-medium">{currentView.replace('-', ' ')}</span>
                </div>
                <h1 className="text-lg md:text-2xl font-extrabold text-white tracking-tight truncate">
                  {currentView === 'explore' && 'Campus Lost & Found Hub'}
                  {currentView === 'my-items' && 'My Active Reports'}
                  {currentView === 'my-claims' && 'My Ownership Claims'}
                  {currentView === 'notifications' && 'Alerts & System Activity'}
                  {currentView === 'admin' && 'Campus Administration Console'}
                </h1>
              </div>
            </div>

            {/* Quick Actions */}
            <div className="flex items-center gap-3 shrink-0">
              <button
                onClick={() => {
                  if (!user) setShowAuthModal(true);
                  else setShowReportModal(true);
                }}
                className="py-2.5 px-4 rounded-xl font-bold text-xs bg-gradient-to-r from-indigo-600 via-indigo-500 to-blue-600 hover:from-indigo-500 hover:to-blue-500 text-white shadow-lg shadow-indigo-600/30 flex items-center gap-2 transition duration-200 border border-indigo-400/20 active:scale-95"
              >
                <PlusCircle className="w-4 h-4 text-cyan-300" />
                <span className="hidden sm:inline">Report Item</span>
                <span className="sm:hidden">Report</span>
              </button>
            </div>
          </div>
        </header>

        {/* View Content Container */}
        <div className="flex-1 p-4 md:p-8 max-w-7xl w-full mx-auto">
          {/* EXPLORE / SEARCH VIEW */}
          {(currentView === 'explore' || currentView === 'my-items') && (
            <div className="space-y-6">
              {/* SaaS Hero Banner for Explore View */}
              {currentView === 'explore' && (
                <div className="relative rounded-3xl bg-gradient-to-r from-indigo-950/70 via-slate-900/90 to-slate-950/90 border border-indigo-500/20 p-6 md:p-8 overflow-hidden shadow-2xl">
                  {/* Decorative background glow circle */}
                  <div className="absolute top-0 right-0 -mr-16 -mt-16 w-64 h-64 bg-indigo-600/10 rounded-full blur-3xl pointer-events-none" />
                  <div className="absolute bottom-0 right-20 w-48 h-48 bg-cyan-500/10 rounded-full blur-2xl pointer-events-none" />

                  <div className="relative z-10 max-w-2xl">
                    <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/15 border border-indigo-500/30 text-indigo-300 text-xs font-semibold mb-3">
                      <Sparkles className="w-3.5 h-3.5 text-cyan-400" />
                      <span>Smart Matching Neural Algorithm Active</span>
                    </div>
                    <h2 className="text-2xl md:text-3xl font-extrabold text-white tracking-tight leading-tight">
                      Find or Report Any Campus Belonging in Seconds
                    </h2>
                    <p className="text-xs md:text-sm text-slate-300 mt-2 leading-relaxed">
                      Verified university network connecting lost and recovered electronics, IDs, wallets, and keys with automated evidence matching.
                    </p>
                  </div>
                </div>
              )}

              {/* Search and Filters Bar */}
              {currentView === 'explore' && (
                <div className="bg-[#0c1222]/90 border border-slate-800/90 rounded-2xl p-4 md:p-5 backdrop-blur-md space-y-4 shadow-xl">
                  {/* Search Input Bar */}
                  <form onSubmit={handleSearchSubmit} className="flex gap-2">
                    <div className="relative flex-1">
                      <Search className="w-4 h-4 text-slate-500 absolute left-3.5 top-3.5" />
                      <input
                        type="text"
                        placeholder="Search items by keywords (e.g. MacBook, lanyard, AirPods, hydro flask)..."
                        value={searchQuery}
                        onChange={(e) => setSearchQuery(e.target.value)}
                        className="w-full pl-10 pr-4 py-2.5 rounded-xl bg-slate-900/90 border border-slate-700/80 text-white placeholder-slate-500 text-xs focus:outline-none focus:border-indigo-500 transition"
                      />
                    </div>
                    <button
                      type="submit"
                      className="py-2.5 px-5 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white text-xs font-bold shadow-md shadow-indigo-600/30 transition duration-200"
                    >
                      Search
                    </button>
                  </form>

                  {/* Filter Pills & Selects */}
                  <div className="flex flex-wrap items-center justify-between gap-3 pt-3 border-t border-slate-800 text-xs">
                    {/* Type Filter Buttons */}
                    <div className="flex items-center gap-1 p-1 bg-slate-900 rounded-xl border border-slate-800">
                      {['ALL', 'LOST', 'FOUND'].map((t) => (
                        <button
                          key={t}
                          onClick={() => { setSelectedType(t); setPage(0); }}
                          className={`py-1 px-3 rounded-lg font-bold text-[11px] transition ${
                            selectedType === t
                              ? 'bg-indigo-600 text-white shadow-sm'
                              : 'text-slate-400 hover:text-slate-200'
                          }`}
                        >
                          {t === 'ALL' ? 'All Types' : t}
                        </button>
                      ))}
                    </div>

                    <div className="flex flex-wrap items-center gap-3">
                      {/* Category Dropdown */}
                      <div className="flex items-center gap-2">
                        <span className="text-slate-400 text-[11px] font-semibold uppercase">Category:</span>
                        <select
                          value={selectedCategory}
                          onChange={(e) => { setSelectedCategory(e.target.value); setPage(0); }}
                          className="px-3 py-1.5 rounded-xl bg-slate-900 border border-slate-700 text-slate-200 text-xs focus:outline-none focus:border-indigo-500 font-medium"
                        >
                          {CATEGORIES.map((c) => (
                            <option key={c} value={c}>{c}</option>
                          ))}
                        </select>
                      </div>

                      {/* Status Dropdown */}
                      <div className="flex items-center gap-2">
                        <span className="text-slate-400 text-[11px] font-semibold uppercase">Status:</span>
                        <select
                          value={selectedStatus}
                          onChange={(e) => { setSelectedStatus(e.target.value); setPage(0); }}
                          className="px-3 py-1.5 rounded-xl bg-slate-900 border border-slate-700 text-slate-200 text-xs focus:outline-none focus:border-indigo-500 font-medium"
                        >
                          <option value="ALL">All Statuses</option>
                          <option value="OPEN">Open</option>
                          <option value="CLAIM_PENDING">Claim Pending</option>
                          <option value="RECOVERED">Recovered</option>
                        </select>
                      </div>
                    </div>
                  </div>
                </div>
              )}

              {/* Telemetry bar showing count and refresh */}
              <div className="flex items-center justify-between text-xs text-slate-400 px-1 font-medium">
                <div className="flex items-center gap-2">
                  <span>Displaying <strong className="text-slate-200">{items.length}</strong> of {totalElements} items</span>
                  {selectedType !== 'ALL' && (
                    <span className="px-2 py-0.5 rounded-full bg-slate-800 text-[10px] text-indigo-300 font-mono">
                      filter: {selectedType}
                    </span>
                  )}
                </div>
                <button
                  onClick={fetchItems}
                  className="flex items-center gap-1.5 text-indigo-400 hover:text-indigo-300 font-semibold transition"
                >
                  <RefreshCw className={`w-3.5 h-3.5 ${loading ? 'animate-spin' : ''}`} />
                  <span>Sync Catalog</span>
                </button>
              </div>

              {/* Items Grid */}
              {loading ? (
                <div className="py-24 flex flex-col items-center justify-center text-slate-400 gap-3">
                  <div className="w-10 h-10 border-2 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
                  <span className="text-xs font-mono text-indigo-300">Scanning campus database...</span>
                </div>
              ) : items.length === 0 ? (
                <div className="py-20 text-center text-slate-500 border border-dashed border-slate-800 rounded-3xl p-8 bg-slate-900/20">
                  <Search className="w-12 h-12 text-slate-700 mx-auto mb-3" />
                  <h3 className="text-base font-bold text-slate-300">No matching campus records</h3>
                  <p className="text-xs text-slate-500 mt-1 max-w-sm mx-auto">
                    Try adjusting your search keywords, switching categories, or clearing type filters.
                  </p>
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
                  {items.map((item) => (
                    <ItemCard
                      key={item.id}
                      item={item}
                      user={user}
                      onViewDetails={(it) => setActiveDetailItem(it)}
                      onFindMatches={(it) => setActiveMatchItem(it)}
                      onClaim={(it) => {
                        if (!user) setShowAuthModal(true);
                        else setActiveClaimItem(it);
                      }}
                    />
                  ))}
                </div>
              )}

              {/* Pagination Controls */}
              {totalPages > 1 && (
                <div className="flex items-center justify-center gap-2 pt-6 pb-8">
                  <button
                    disabled={page === 0}
                    onClick={() => setPage(p => Math.max(0, p - 1))}
                    className="p-2.5 rounded-xl bg-slate-900 hover:bg-slate-800 disabled:opacity-30 text-slate-200 border border-slate-800 transition"
                  >
                    <ChevronLeft className="w-4 h-4" />
                  </button>
                  <span className="text-xs text-slate-400 px-4 font-mono font-medium">
                    Page {page + 1} of {totalPages}
                  </span>
                  <button
                    disabled={page >= totalPages - 1}
                    onClick={() => setPage(p => p + 1)}
                    className="p-2.5 rounded-xl bg-slate-900 hover:bg-slate-800 disabled:opacity-30 text-slate-200 border border-slate-800 transition"
                  >
                    <ChevronRight className="w-4 h-4" />
                  </button>
                </div>
              )}
            </div>
          )}

          {/* NOTIFICATIONS VIEW */}
          {currentView === 'notifications' && (
            <NotificationsView onRefreshCount={fetchUnreadCount} />
          )}

          {/* MY CLAIMS VIEW */}
          {currentView === 'my-claims' && (
            <MyClaimsView />
          )}

          {/* ADMIN PANEL VIEW */}
          {currentView === 'admin' && (
            <AdminPanel />
          )}
        </div>
      </main>

      {/* MODALS */}
      {showAuthModal && (
        <AuthModal
          onClose={() => setShowAuthModal(false)}
          onSuccess={() => {
            fetchUnreadCount();
            fetchItems();
          }}
        />
      )}

      {showReportModal && (
        <ReportItemModal
          user={user}
          onClose={() => setShowReportModal(false)}
          onSuccess={() => {
            fetchItems();
            fetchUnreadCount();
          }}
        />
      )}

      {activeClaimItem && (
        <ClaimModal
          item={activeClaimItem}
          onClose={() => setActiveClaimItem(null)}
          onSuccess={() => {
            fetchItems();
            fetchUnreadCount();
          }}
        />
      )}

      {activeMatchItem && (
        <SmartMatchModal
          item={activeMatchItem}
          onClose={() => setActiveMatchItem(null)}
          onSelectCandidate={(cand) => {
            setActiveDetailItem(cand);
          }}
        />
      )}

      {activeDetailItem && (
        <ItemDetailModal
          item={activeDetailItem}
          user={user}
          onClose={() => setActiveDetailItem(null)}
          onDeleteSuccess={() => {
            fetchItems();
          }}
          onMatchesClick={(it) => {
            setActiveDetailItem(null);
            setActiveMatchItem(it);
          }}
          onClaimClick={(it) => {
            setActiveDetailItem(null);
            if (!user) setShowAuthModal(true);
            else setActiveClaimItem(it);
          }}
        />
      )}
    </div>
  );
}
