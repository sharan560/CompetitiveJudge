import { Routes, Route } from 'react-router-dom';

function App() {
  return (
    <div className="min-h-screen bg-slate-950 text-white font-sans selection:bg-indigo-500/30">
      <nav className="border-b border-white/10 px-6 py-4 flex items-center justify-between backdrop-blur-md bg-slate-950/80 sticky top-0 z-50">
        <div className="flex items-center gap-2">
          <div className="w-8 h-8 rounded bg-indigo-500 flex items-center justify-center font-bold">
            CP
          </div>
          <span className="font-bold text-xl tracking-tight">JudgePlatform</span>
        </div>
        <div className="flex gap-6 text-sm font-medium text-slate-300">
          <a href="#" className="hover:text-white transition-colors">Contests</a>
          <a href="#" className="hover:text-white transition-colors">Problems</a>
          <a href="#" className="hover:text-white transition-colors">Leaderboard</a>
        </div>
      </nav>

      <main className="container mx-auto px-6 py-12">
        <Routes>
          <Route path="/" element={
            <div className="flex flex-col items-center justify-center text-center mt-20">
              <h1 className="text-5xl font-extrabold tracking-tight lg:text-6xl mb-6 bg-gradient-to-r from-indigo-400 to-cyan-400 bg-clip-text text-transparent">
                Elevate Your Coding Skills
              </h1>
              <p className="text-xl text-slate-400 max-w-2xl mb-10">
                A production-ready competitive programming platform designed for colleges. Compete, practice, and climb the leaderboard.
              </p>
              <div className="flex gap-4">
                <button className="px-6 py-3 rounded-md bg-indigo-600 hover:bg-indigo-700 font-medium transition-all shadow-lg shadow-indigo-500/20">
                  Explore Contests
                </button>
                <button className="px-6 py-3 rounded-md bg-slate-800 hover:bg-slate-700 font-medium transition-all border border-slate-700">
                  Login to Platform
                </button>
              </div>
            </div>
          } />
        </Routes>
      </main>
    </div>
  );
}

export default App;
