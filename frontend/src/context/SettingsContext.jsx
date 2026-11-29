import React, { createContext, useContext, useEffect, useState } from "react";
import { useAuth } from "./AuthContext";
import settingsService from "../services/settingsService";

const SettingsContext = createContext();

export const SettingsProvider = ({ children }) => {
  const { isAuthenticated, loading: authLoading } = useAuth();

  const [settings, setSettings] = useState({});
  const [settingsLoading, setSettingsLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;

    const fetchSettings = async () => {
      if (authLoading) return;

      if (!isAuthenticated) {
        setSettings({});
        setSettingsLoading(false);
        return;
      }

      try {
        setSettingsLoading(true);

        const data = await settingsService.getSettings();

        if (!cancelled) {
          setSettings(data);
        }
      } catch (error) {
        console.error("Settings loading error:", error);
      } finally {
        if (!cancelled) {
          setSettingsLoading(false);
        }
      }
    };

    fetchSettings();

    return () => {
      cancelled = true;
    };
  }, [isAuthenticated, authLoading]);

  return <SettingsContext.Provider value={{ settings, settingsLoading }}>{children}</SettingsContext.Provider>;
};

export const useSettings = () => useContext(SettingsContext);
