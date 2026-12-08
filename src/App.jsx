import { useEffect, useState } from "react";
import { Routes, Route, Navigate } from "react-router-dom";
import api from "./api";
import Header from "./components/Header";
import LoginPage from "./pages/LoginPage";
import HomePage from "./pages/HomePage";
import CountdownPage from "./pages/CountdownPage";
import ApplyPage from "./pages/ApplyPage";
import RecordsPage from "./pages/RecordsPage";
import ProfessorPage from "./pages/ProfessorPage";

function App() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api
        .get("/api/user/me")
        .then((res) => setUser(res.data))
        .catch(() => setUser(null))
        .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return <div className="loading">불러오는 중...</div>;
  }

  const isStudent = user && user.role === "STUDENT";
  const isProfessor = user && user.role === "PROFESSOR";

  let homePage = <LoginPage />;
  if (isStudent) {
    homePage = <Navigate to="/student" />;
  }
  if (isProfessor) {
    homePage = <Navigate to="/prof" />;
  }

  return (
      <>
        {user && <Header user={user} />}
        <main className={isStudent ? "mobile-page" : "container"}>
          <Routes>
            <Route path="/" element={homePage} />
            <Route path="/student" element={isStudent ? <HomePage /> : <Navigate to="/" />} />
            <Route path="/student/countdown" element={isStudent ? <CountdownPage /> : <Navigate to="/" />} />
            <Route path="/student/apply" element={isStudent ? <ApplyPage /> : <Navigate to="/" />} />
            <Route path="/student/records" element={isStudent ? <RecordsPage /> : <Navigate to="/" />} />
            <Route path="/prof" element={isProfessor ? <ProfessorPage user={user} /> : <Navigate to="/" />} />
            <Route path="*" element={<Navigate to="/" />} />
          </Routes>
        </main>
      </>
  );
}

export default App;