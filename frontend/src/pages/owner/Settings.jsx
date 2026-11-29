import { useAuth } from "../../context/AuthContext";
import Navbar from "../../components/Navbar";
import Sidebar from "../../components/Sidebar";
import Button from "../../components/Button";
import Loading from "../../components/Loading";
import "../../styles/Settings.css";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import settingsService from "../../services/settingsService";

function Settings() {
  const { user } = useAuth();

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [settings, setSettings] = useState({
    AUTO_DIESEL_PRICE: "",
    COST_PER_KM_PLAIN: "",
    COST_PER_KM_HILL: "",
    MINIMUM_BOOKING_DISTANCE: "",
    MAXIMUM_BOOKING_DISTANCE: "",
    CURRENT_PASSWORD: "",
    NEW_PASSWORD: "",
    CONFIRM_PASSWORD: "",
    USER_ID: "",
  });

  useEffect(() => {
    loadSettings();
  }, []);

  const loadSettings = async () => {
    try {
      setLoading(true);
      setError("");

      const data = await settingsService.getSettings();

      setSettings((prev) => ({
        ...prev,
        ...data,
        USER_ID: String(user.ownerId),
        CURRENT_PASSWORD: "",
        NEW_PASSWORD: "",
        CONFIRM_PASSWORD: "",
      }));
    } catch (error) {
      console.error(error);
      setError("Failed to load settings.");
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setError("");

    setSettings((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  const handleSubmit = async () => {
    setError("");
    setSuccess("");

    // CHECK REQUIRED FIELDS

    const requiredFields = [
      ["COST_PER_KM_PLAIN", "Cost per KM"],
      ["COST_PER_KM_HILL", "Cost per KM"],
      ["MINIMUM_BOOKING_DISTANCE", "Allowed Distance"],
      ["MAXIMUM_BOOKING_DISTANCE", "Allowed Distance"],
      ["AUTO_DIESEL_PRICE", "Fuel Price"],
    ];

    for (const [field, label] of requiredFields) {
      if (!String(settings[field] ?? "").trim()) {
        setError(`${label} is required.`);
        return;
      }
    }

    // TYPE CONVERSION OF VARIABLES

    const payload = {
      AUTO_DIESEL_PRICE: Number(Number(settings.AUTO_DIESEL_PRICE).toFixed(2)),
      COST_PER_KM_PLAIN: Number(Number(settings.COST_PER_KM_PLAIN).toFixed(2)),
      COST_PER_KM_HILL: Number(Number(settings.COST_PER_KM_HILL).toFixed(2)),
      MINIMUM_BOOKING_DISTANCE: Number(settings.MINIMUM_BOOKING_DISTANCE),
      MAXIMUM_BOOKING_DISTANCE: Number(settings.MAXIMUM_BOOKING_DISTANCE),
    };

    // VARIABLE VALIDATION

    if (payload.AUTO_DIESEL_PRICE < 0.0) {
      setError("Enter a valid fuel price.");
      return;
    }

    if (payload.COST_PER_KM_PLAIN < 0.0 || payload.COST_PER_KM_HILL < 0.0) {
      setError("Enter valid costs per kilometers.");
      return;
    }

    if (
      payload.MINIMUM_BOOKING_DISTANCE < 0.0 ||
      payload.MAXIMUM_BOOKING_DISTANCE < 0.0 ||
      payload.MAXIMUM_BOOKING_DISTANCE < payload.MINIMUM_BOOKING_DISTANCE
    ) {
      setError("Enter valid allowed distances.");
      return;
    }

    // PASSWORD CHANGE VALIDATION

    const passwordChangeRequested = settings.CURRENT_PASSWORD !== "" || settings.NEW_PASSWORD !== "" || settings.CONFIRM_PASSWORD !== "";

    console.log(settings);
    if (passwordChangeRequested) {
      if (!settings.CURRENT_PASSWORD || !settings.NEW_PASSWORD || !settings.CONFIRM_PASSWORD) {
        setError("All password fields are required.");
        return;
      }

      if (settings.NEW_PASSWORD !== settings.CONFIRM_PASSWORD) {
        setError("New password and confirmation password do not match.");
        return;
      }

      if (settings.NEW_PASSWORD.length < 8) {
        setError("New password must be at least 8 characters.");
        return;
      }
    }

    try {
      setLoading(true);
      const response = await settingsService.saveSettings(settings);
      setSuccess("Settings saved.");
    } catch (error) {
      setError("Unable to save settings.");
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="settings">
        <Sidebar />
        <div className="settings-main">
          <Navbar />
          <div className="settings-content">
            <Loading message="Loading bookings..." />;
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="settings">
      <Sidebar />
      <div className="settings-main">
        <Navbar />
        <div className="settings-content">
          <div className="settings-header">
            <div>
              <h1>Settings</h1>
            </div>
          </div>
          <div className="settings-section">
            <div className="settings-section-header">
              <h2>Booking</h2>
              <p>
                Cost per kilometer may vary between buses. You can configure individual cost multipliers in Bus Management. (Distance x Cost/KM x Bus
                Multiplier)
              </p>
            </div>
            <div className="settings-section-content">
              <div className="form-group">
                <label>Cost per KM (Plain Roads)</label>
                <input
                  type="number"
                  step="0.01"
                  min="0"
                  placeholder="242.11"
                  name="COST_PER_KM_PLAIN"
                  value={settings.COST_PER_KM_PLAIN}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group">
                <label>Cost per KM (Hillside Roads)</label>
                <input
                  type="number"
                  step="0.01"
                  min="0"
                  placeholder="420.11"
                  name="COST_PER_KM_HILL"
                  value={settings.COST_PER_KM_HILL}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group">
                <label>Minimum Distance Allowed (KM)</label>
                <input
                  type="number"
                  step="1"
                  min="0"
                  placeholder="10"
                  name="MINIMUM_BOOKING_DISTANCE"
                  value={settings.MINIMUM_BOOKING_DISTANCE}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group">
                <label>Maximum Distance Allowed (KM)</label>
                <input
                  type="number"
                  step="1"
                  min="0"
                  placeholder="600"
                  name="MAXIMUM_BOOKING_DISTANCE"
                  value={settings.MAXIMUM_BOOKING_DISTANCE}
                  onChange={handleChange}
                  required
                />
              </div>
            </div>
          </div>
          <div className="settings-section">
            <div className="settings-section-header">
              <h2>Fuel</h2>
              <p>The fuel price entered here will be used to calculate the number of litres filled based on the total fuel cost.</p>
            </div>
            <div className="settings-section-content">
              <div className="form-group">
                <label>Current Auto Diesel Price</label>
                <input
                  type="number"
                  step="0.01"
                  min="0"
                  placeholder="450.00"
                  name="AUTO_DIESEL_PRICE"
                  value={settings.AUTO_DIESEL_PRICE}
                  onChange={handleChange}
                  required
                />
              </div>
            </div>
          </div>
          <div className="settings-section">
            <div className="settings-section-header">
              <h2>Account</h2>
              <p>Password of the admin account can be changed here.</p>
            </div>
            <div className="settings-section-content">
              <div className="form-group">
                <label htmlFor="CURRENT_PASSWORD">Current Password</label>
                <input
                  type="password"
                  id="CURRENT_PASSWORD"
                  name="CURRENT_PASSWORD"
                  value={settings.CURRENT_PASSWORD}
                  autoComplete="current-password"
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group"></div>
              <div className="form-group">
                <label htmlFor="NEW_PASSWORD">New Password</label>
                <input
                  type="password"
                  id="NEW_PASSWORD"
                  name="NEW_PASSWORD"
                  value={settings.NEW_PASSWORD}
                  autoComplete="new-password"
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group">
                <label htmlFor="CONFIRM_PASSWORD">Confirm New Password</label>
                <input
                  type="password"
                  id="CONFIRM_PASSWORD"
                  name="CONFIRM_PASSWORD"
                  value={settings.CONFIRM_PASSWORD}
                  autoComplete="new-password"
                  onChange={handleChange}
                  required
                />
              </div>
            </div>
          </div>
          <div className="settings-section">
            <div className="settings-submition">
              <p className={error ? "error" : ""}>{error && error}</p>
              <p className={success ? "success" : ""}>{success && success}</p>
              <Button onClick={handleSubmit} className="primary-button">
                Save
              </Button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Settings;
