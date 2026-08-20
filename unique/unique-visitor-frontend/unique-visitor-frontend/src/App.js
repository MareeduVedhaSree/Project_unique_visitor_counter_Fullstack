import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { motion, AnimatePresence } from 'framer-motion';
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import {
  FaUsers,
  FaUserPlus,
  FaSearch,
  FaRedo,
  FaChartBar,
  FaList,
  FaMoon,
  FaSun,
  FaCheckCircle,
  FaTimesCircle,
  FaClock,
  FaGlobe,
  FaCrown
} from 'react-icons/fa';
import { Line } from 'react-chartjs-2';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
} from 'chart.js';
import './App.css';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
);

const API_BASE = 'http://localhost:8080/api/visitors';

function App() {
  // State
  const [darkMode, setDarkMode] = useState(false);
  const [visitorId, setVisitorId] = useState('');
  const [ipAddress, setIpAddress] = useState('');
  const [userAgent, setUserAgent] = useState('');
  const [checkId, setCheckId] = useState('');
  const [uniqueCount, setUniqueCount] = useState(0);
  const [sessionCount, setSessionCount] = useState(0);
  const [totalVisits, setTotalVisits] = useState(0);
  const [windowDuration, setWindowDuration] = useState('0s');
  const [visitors, setVisitors] = useState([]);
  const [recentActivity, setRecentActivity] = useState([]);
  const [trackResult, setTrackResult] = useState(null);
  const [checkResult, setCheckResult] = useState(null);
  const [actionResult, setActionResult] = useState(null);
  const [isOnline, setIsOnline] = useState(false);
  const [loading, setLoading] = useState(false);
  const [stats, setStats] = useState({});

  // Chart Data
  const [chartData, setChartData] = useState({
    labels: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    datasets: [
      {
        label: 'Unique Visitors',
        data: [0, 0, 0, 0, 0, 0, 0],
        borderColor: 'rgb(75, 192, 192)',
        backgroundColor: 'rgba(75, 192, 192, 0.2)',
        fill: true,
        tension: 0.4
      }
    ]
  });

  // ===== API Calls =====
  const healthCheck = async () => {
    try {
      const res = await axios.get(`${API_BASE}/health`);
      if (res.status === 200) {
        setIsOnline(true);
        toast.success('🟢 Backend Connected!');
      }
    } catch (error) {
      setIsOnline(false);
      toast.error('🔴 Backend Offline!');
    }
  };

  const getCount = async () => {
    try {
      const res = await axios.get(`${API_BASE}/count`);
      if (res.status === 200) {
        setUniqueCount(res.data.uniqueVisitorCount || 0);
        updateChart(res.data.uniqueVisitorCount || 0);
      }
    } catch (error) {
      console.error('Error fetching count:', error);
    }
  };

  const getStats = async () => {
    try {
      const res = await axios.get(`${API_BASE}/stats`);
      if (res.status === 200) {
        setStats(res.data);
        setSessionCount(res.data.sessionVisitors || 0);
        setTotalVisits(res.data.totalVisits || 0);
        setWindowDuration(res.data.windowDuration || '0s');
        setActionResult(res.data);
      }
    } catch (error) {
      setActionResult({ error: 'Failed to fetch stats' });
    }
  };

  const trackVisitor = async () => {
    if (!visitorId.trim()) {
      toast.warning('⚠️ Please enter a Visitor ID');
      return;
    }

    setLoading(true);
    try {
      const res = await axios.post(`${API_BASE}/track`, {
        visitorId: visitorId.trim(),
        ipAddress: ipAddress.trim() || '127.0.0.1',
        userAgent: userAgent.trim() || 'Browser'
      });

      if (res.status === 200) {
        setTrackResult(res.data);
        setRecentActivity(prev => [
          {
            id: visitorId.trim(),
            time: new Date().toLocaleTimeString(),
            status: res.data.isNewVisitor ? 'New' : 'Returning'
          },
          ...prev.slice(0, 9)
        ]);
        
        toast.success(res.data.isNewVisitor ? '🎉 New Visitor!' : '👋 Welcome Back!');
        
        await getCount();
        await getStats();
        await getAllVisitors();
        
        setVisitorId('');
        setIpAddress('');
        setUserAgent('');
      }
    } catch (error) {
      toast.error('❌ Error tracking visitor');
      setTrackResult({ error: error.response?.data?.message || error.message });
    }
    setLoading(false);
  };

  const checkVisitor = async () => {
    if (!checkId.trim()) {
      toast.warning('⚠️ Please enter a Visitor ID');
      return;
    }

    try {
      const res = await axios.get(`${API_BASE}/check/${checkId.trim()}`);
      if (res.status === 200) {
        setCheckResult(res.data);
        toast.success(res.data.exists ? '✅ Visitor Found!' : '❌ Visitor Not Found');
      }
    } catch (error) {
      setCheckResult({ error: error.response?.data?.message || error.message });
      toast.error('❌ Error checking visitor');
    }
  };

  const resetWindow = async () => {
    if (!window.confirm('⚠️ Are you sure you want to reset all data?')) return;

    try {
      const res = await axios.post(`${API_BASE}/reset`);
      if (res.status === 200) {
        setActionResult(res.data);
        toast.success('🔄 Window Reset Successfully!');
        await getCount();
        await getStats();
        await getAllVisitors();
        setRecentActivity([]);
      }
    } catch (error) {
      toast.error('❌ Error resetting window');
    }
  };

  const getAllVisitors = async () => {
    try {
      const res = await axios.get(`${API_BASE}/all`);
      if (res.status === 200) {
        setVisitors(res.data.visitors || []);
        setActionResult(res.data);
      }
    } catch (error) {
      setActionResult({ error: 'Failed to fetch visitors' });
    }
  };

  const updateChart = (count) => {
    setChartData(prev => {
      const newData = [...prev.datasets[0].data];
      newData.push(count);
      if (newData.length > 7) newData.shift();
      return {
        ...prev,
        datasets: [{ ...prev.datasets[0], data: newData }]
      };
    });
  };

  // ===== Auto Refresh =====
  useEffect(() => {
    healthCheck();
    getCount();
    getStats();
    getAllVisitors();

    const interval = setInterval(() => {
      getCount();
      getStats();
    }, 5000);

    return () => clearInterval(interval);
  }, []);

  // ===== Render =====
  return (
    <div className={`app ${darkMode ? 'dark' : 'light'}`}>
      <ToastContainer position="top-right" theme={darkMode ? 'dark' : 'light'} />

      {/* Navbar */}
      <nav className="navbar glass">
        <div className="nav-left">
          <motion.div 
            className="logo"
            whileHover={{ scale: 1.05 }}
          >
            <FaCrown className="logo-icon" />
            <span>UniqueVisitors</span>
          </motion.div>
        </div>
        <div className="nav-right">
          <div className="status-badge">
            <span className={`status-dot ${isOnline ? 'online' : 'offline'}`}></span>
            <span className={`status-text ${isOnline ? 'online' : 'offline'}`}>
              {isOnline ? 'Online' : 'Offline'}
            </span>
          </div>
          <motion.button 
            className="theme-toggle"
            whileTap={{ scale: 0.9 }}
            onClick={() => setDarkMode(!darkMode)}
          >
            {darkMode ? <FaSun /> : <FaMoon />}
          </motion.button>
        </div>
      </nav>

      {/* Hero */}
      <motion.section 
        className="hero"
        initial={{ opacity: 0, y: -20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.5 }}
      >
        <h1>📊 Real-Time Unique Visitor Tracker</h1>
        <p>Powered by <strong>HashSet</strong> - O(1) De-duplication</p>
        <div className="hero-badges">
          <span className="badge">⚡ O(1) Performance</span>
          <span className="badge">🛡️ Auto De-duplication</span>
          <span className="badge">📈 Real-time Analytics</span>
        </div>
      </motion.section>

      {/* Stats Cards */}
      <motion.section 
        className="stats"
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        transition={{ delay: 0.2 }}
      >
        <motion.div className="stat-card gradient-1" whileHover={{ y: -8 }}>
          <div className="stat-icon"><FaUsers /></div>
          <div className="stat-number">{uniqueCount}</div>
          <div className="stat-label">Unique Visitors</div>
        </motion.div>
        <motion.div className="stat-card gradient-2" whileHover={{ y: -8 }}>
          <div className="stat-icon"><FaGlobe /></div>
          <div className="stat-number">{sessionCount}</div>
          <div className="stat-label">Session Visitors</div>
        </motion.div>
        <motion.div className="stat-card gradient-3" whileHover={{ y: -8 }}>
          <div className="stat-icon"><FaChartBar /></div>
          <div className="stat-number">{totalVisits}</div>
          <div className="stat-label">Total Visits</div>
        </motion.div>
        <motion.div className="stat-card gradient-4" whileHover={{ y: -8 }}>
          <div className="stat-icon"><FaClock /></div>
          <div className="stat-number">{windowDuration}</div>
          <div className="stat-label">Window Duration</div>
        </motion.div>
      </motion.section>

      {/* Chart */}
      <motion.section 
        className="chart-section"
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        transition={{ delay: 0.3 }}
      >
        <h2>📈 Visitor Trend</h2>
        <div className="chart-container">
          <Line data={chartData} options={{
            responsive: true,
            plugins: {
              legend: {
                labels: {
                  color: darkMode ? '#fff' : '#333'
                }
              }
            },
            scales: {
              x: {
                ticks: { color: darkMode ? '#fff' : '#333' }
              },
              y: {
                ticks: { color: darkMode ? '#fff' : '#333' },
                beginAtZero: true
              }
            }
          }} />
        </div>
      </motion.section>

      {/* Main Actions */}
      <section className="actions-grid">
        {/* Track Visitor */}
        <motion.div 
          className="action-card"
          whileHover={{ y: -4 }}
        >
          <h2><FaUserPlus /> Track Visitor</h2>
          <div className="input-group">
            <input
              type="text"
              placeholder="Visitor ID *"
              value={visitorId}
              onChange={(e) => setVisitorId(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && trackVisitor()}
              className="glass-input"
            />
            <input
              type="text"
              placeholder="IP Address"
              value={ipAddress}
              onChange={(e) => setIpAddress(e.target.value)}
              className="glass-input"
            />
            <input
              type="text"
              placeholder="User Agent"
              value={userAgent}
              onChange={(e) => setUserAgent(e.target.value)}
              className="glass-input"
            />
            <motion.button 
              className="btn-primary"
              whileTap={{ scale: 0.95 }}
              onClick={trackVisitor}
              disabled={loading}
            >
              {loading ? '⏳ Tracking...' : '🚀 Track Visitor'}
            </motion.button>
          </div>
          {trackResult && (
            <motion.pre 
              className={`result-box ${trackResult.isNewVisitor ? 'success' : 'warning'}`}
              initial={{ opacity: 0, height: 0 }}
              animate={{ opacity: 1, height: 'auto' }}
            >
              {trackResult.isNewVisitor ? '✅' : '🔄'} {JSON.stringify(trackResult, null, 2)}
            </motion.pre>
          )}
        </motion.div>

        {/* Check Visitor */}
        <motion.div 
          className="action-card"
          whileHover={{ y: -4 }}
        >
          <h2><FaSearch /> Check Visitor</h2>
          <div className="input-group">
            <input
              type="text"
              placeholder="Enter Visitor ID"
              value={checkId}
              onChange={(e) => setCheckId(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && checkVisitor()}
              className="glass-input"
            />
            <motion.button 
              className="btn-secondary"
              whileTap={{ scale: 0.95 }}
              onClick={checkVisitor}
            >
              🔍 Check
            </motion.button>
          </div>
          {checkResult && (
            <motion.pre 
              className={`result-box ${checkResult.exists ? 'success' : 'error'}`}
              initial={{ opacity: 0, height: 0 }}
              animate={{ opacity: 1, height: 'auto' }}
            >
              {checkResult.exists ? '✅' : '❌'} {JSON.stringify(checkResult, null, 2)}
            </motion.pre>
          )}
        </motion.div>

        {/* Actions */}
        <motion.div 
          className="action-card"
          whileHover={{ y: -4 }}
        >
          <h2>⚙️ Actions</h2>
          <div className="button-group">
            <motion.button 
              className="btn-reset"
              whileTap={{ scale: 0.95 }}
              onClick={resetWindow}
            >
              <FaRedo /> Reset Window
            </motion.button>
            <motion.button 
              className="btn-all"
              whileTap={{ scale: 0.95 }}
              onClick={getAllVisitors}
            >
              <FaList /> All Visitors
            </motion.button>
            <motion.button 
              className="btn-stats"
              whileTap={{ scale: 0.95 }}
              onClick={getStats}
            >
              <FaChartBar /> Get Stats
            </motion.button>
          </div>
          {actionResult && (
            <motion.pre 
              className="result-box success"
              initial={{ opacity: 0, height: 0 }}
              animate={{ opacity: 1, height: 'auto' }}
            >
              {JSON.stringify(actionResult, null, 2)}
            </motion.pre>
          )}
        </motion.div>
      </section>

      {/* Visitors List */}
      <motion.section 
        className="visitors-section"
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        transition={{ delay: 0.4 }}
      >
        <div className="visitors-header">
          <h2><FaList /> All Unique Visitors</h2>
          <span className="count-badge">{visitors.length}</span>
        </div>
        <div className="visitors-container">
          {visitors.length === 0 ? (
            <p className="empty-msg">🚀 No visitors tracked yet. Start tracking!</p>
          ) : (
            visitors.map((id, index) => (
              <motion.span 
                key={index} 
                className="visitor-tag"
                initial={{ opacity: 0, scale: 0.8 }}
                animate={{ opacity: 1, scale: 1 }}
                transition={{ delay: index * 0.05 }}
                whileHover={{ scale: 1.1 }}
              >
                {id}
              </motion.span>
            ))
          )}
        </div>
      </motion.section>

      {/* Recent Activity */}
      {recentActivity.length > 0 && (
        <motion.section 
          className="activity-section"
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 0.5 }}
        >
          <h2>🕐 Recent Activity</h2>
          <div className="activity-list">
            {recentActivity.map((item, index) => (
              <motion.div 
                key={index} 
                className="activity-item"
                initial={{ opacity: 0, x: -20 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ delay: index * 0.1 }}
              >
                <span className="activity-id">{item.id}</span>
                <span className="activity-status">
                  {item.status === 'New' ? 
                    <span className="status-new"><FaCheckCircle /> New</span> : 
                    <span className="status-returning"><FaTimesCircle /> Returning</span>
                  }
                </span>
                <span className="activity-time">{item.time}</span>
              </motion.div>
            ))}
          </div>
        </motion.section>
      )}

      {/* Footer */}
      <footer className="glass">
        <p>
          Built with ❤️ using <strong>React</strong> + <strong>Spring Boot</strong> + 
          <strong>HashSet</strong> + <strong>MySQL</strong>
        </p>
        <p className="footer-sub">
          ⚡ O(1) De-duplication | 🛡️ Thread-safe | 📈 Real-time Analytics
        </p>
      </footer>
    </div>
  );
}

export default App;