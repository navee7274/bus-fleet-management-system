import { useAuth } from "../context/AuthContext";
import { useNavigate } from "react-router-dom";
import { useSettings } from "../context/SettingsContext";

import logoutIcon from "../assets/exit.png";
import settingsIcon from "../assets/settings.png";
import fuelIcon from "../assets/fuel.png";
import calendarIcon from "../assets/calendar.png";

function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const { settings, settingsLoading } = useSettings();

  return (
    <nav className="navbar">
      {" "}
      <div className="navbar-status">
        <div className="navbar-date">
          <img src={calendarIcon} alt="Date icon" />
          {new Date().toLocaleDateString("en-GB", {
            weekday: "long",
            day: "numeric",
            month: "long",
            year: "numeric",
          })}
        </div>
        <div className="navbar-fuel">
          <img src={fuelIcon} alt="Fuel icon" />
          Rs. {settingsLoading ? "Loading..." : settings?.AUTO_DIESEL_PRICE}
        </div>
      </div>
      <div className="navbar-buttons">
        {user && (
          <>
            <button className="navbar-button" onClick={() => navigate("/settings")}>
              <img src={settingsIcon} alt="Settings Icon" />
            </button>
            <button className="navbar-button" onClick={logout}>
              <img src={logoutIcon} alt="Logout Icon" />
            </button>
          </>
        )}
      </div>
    </nav>
  );
}

export default Navbar;
