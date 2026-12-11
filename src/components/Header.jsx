import { logout } from "../api";

function Header({ user }) {
  const handleLogout = () => {
    logout();
    window.location.href = "/";
  };

  return (
      <header className="header">
        <div className="header-inner header-mobile">
          <span className="logo">모수</span>
          <div className="user-box">
            <span>{user.name}</span>
            <button className="btn btn-light" onClick={handleLogout}>
              로그아웃
            </button>
          </div>
        </div>
      </header>
  );
}

export default Header;
