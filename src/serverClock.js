import { useEffect, useState } from "react";
import api from "./api";

let offset = 0;

export function syncServerTime() {
    const sent = Date.now();
    return api.get("/api/server-time").then((res) => {
        const received = Date.now();
        offset = res.data.now - (sent + received) / 2;
    });
}

export function serverNow() {
    return Date.now() + offset;
}

export function formatTime(ms) {
    const d = new Date(ms);
    const p = (n, l = 2) => String(n).padStart(l, "0");
    return p(d.getHours()) + ":" + p(d.getMinutes()) + ":" + p(d.getSeconds()) + "." + p(d.getMilliseconds(), 3);
}

export function useServerClock() {
    const [now, setNow] = useState(serverNow());

    useEffect(() => {
        syncServerTime().catch(() => {});
        const timer = setInterval(() => setNow(serverNow()), 47);
        return () => clearInterval(timer);
    }, []);

    return now;
}