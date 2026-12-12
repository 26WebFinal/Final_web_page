import { useEffect, useState } from "react";
import { Routes, Route, Navigate } from "react-router-dom";
import api, { cachedUser, logout } from "./api";
import Header from "./components/Header";
import LoginPage from "./pages/LoginPage";
import HomePage from "./pages/HomePage";
import CountdownPage from "./pages/CountdownPage";
import ApplyPage from "./pages/ApplyPage";
import RecordsPage from "./pages/RecordsPage";
import ProfessorPage from "./pages/ProfessorPage";
import LecturesPage from "./pages/LecturesPage";

function App() {
  const [user, setUser] = useState(cachedUser);
  const [loading, setLoading] = useState(() => !cachedUser() && !!localStorage.getItem("userId"));

  useEffect(() => {
    if (!localStorage.getItem("userId")) {
      return;
    }
    api
        .get("/api/user/me")
        .then((res) => setUser(res.data))
        .catch((err) => {
          if (err.response?.status === 401) {
            logout();
            setUser(null);
          }
        })
        .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return <div className="loading">불러오는 중...</div>;
  }

  const isStudent = !!user;
  const homePage = isStudent ? <Navigate to="/student" /> : <LoginPage />;

  return (
      <>
        {user && <Header user={user} />}
        <main className="mobile-page">
          <Routes>
            <Route path="/" element={homePage} />
            <Route path="/student" element={isStudent ? <HomePage /> : <Navigate to="/" />} />
            <Route path="/student/countdown" element={isStudent ? <CountdownPage /> : <Navigate to="/" />} />
            <Route path="/student/apply" element={isStudent ? <ApplyPage /> : <Navigate to="/" />} />
            <Route path="/student/records" element={isStudent ? <RecordsPage /> : <Navigate to="/" />} />
            <Route path="/student/prereg" element={isStudent ? <ProfessorPage /> : <Navigate to="/" />} />
            <Route path="/student/lectures" element={isStudent ? <LecturesPage /> : <Navigate to="/" />} />
            <Route path="*"element={<Navigate to="/" />} />
          </Routes>
        </main>
      </>
  );
}

export default App;