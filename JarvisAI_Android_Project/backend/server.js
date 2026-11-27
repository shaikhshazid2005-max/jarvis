const express = require("express");
const app = express();
app.use(express.json({ limit: "1mb" }));

const API_KEY = process.env.AI_API_KEY;
const API_URL = process.env.AI_API_URL || "https://api.openai.com/v1/chat/completions";
const MODEL = process.env.AI_MODEL || "gpt-4o-mini";

const SYSTEM_PROMPT =
  "You are JARVIS, a warm, witty, concise voice assistant. Use the conversation context, " +
  "respond naturally and empathetically to the user's tone, and be honest that you are an AI " +
  "that does not literally feel emotions. Keep replies short enough to be spoken aloud.";

app.get("/", (_req, res) => res.send("JARVIS backend running"));

app.post("/chat", async (req, res) => {
  if (!API_KEY) return res.status(500).json({ error: "AI_API_KEY not set" });
  const msgs = Array.isArray(req.body.messages) ? req.body.messages.slice(-20) : [];
  const clean = msgs
    .filter((m) => m && ["user", "assistant"].includes(m.role) && typeof m.content === "string")
    .map((m) => ({ role: m.role, content: m.content.slice(0, 4000) }));
  try {
    const r = await fetch(API_URL, {
      method: "POST",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${API_KEY}` },
      body: JSON.stringify({ model: MODEL, messages: [{ role: "system", content: SYSTEM_PROMPT }, ...clean] }),
    });
    if (!r.ok) return res.status(502).json({ error: "Upstream error " + r.status });
    const data = await r.json();
    res.json({ reply: data.choices?.[0]?.message?.content?.trim() || "I have nothing to say." });
  } catch (e) {
    res.status(500).json({ error: "Request failed" });
  }
});

app.listen(process.env.PORT || 3000, () => console.log("JARVIS backend listening"));
