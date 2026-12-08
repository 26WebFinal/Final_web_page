import { NavLink } from "react-router-dom";
import { mockLogout } from "../mock";

function Header({ user }) {
  const isStudent = user.role === "STUDENT";

  const handleLogout = () => {
    mockLogout();
    window.location.href = "/";
  };

  return (
      <header className="header">
        <div className={isStudent ? "header-inner header-mobile" : "header-inner"}>
          <span className="logo">모수</span>
          <nav className="nav">{!isStudent && <NavLink to="/prof">수강등록</NavLink>}</nav>
          <div className="user-box">
          <span>
            {user.name} ({isStudent ? "학생" : "교수"})
          </span>
            <button className="btn btn-light" onClick={handleLogout}>
              로그아웃
            </button>
          </div>
        </div>
      </header>
  );
}

export default Header;
