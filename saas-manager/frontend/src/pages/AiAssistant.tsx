import { useEffect, useRef, useState } from 'react';
import { api } from '../lib/api';

type Msg = { role: 'user' | 'assistant'; text: string };

export default function AiAssistant() {
  const [messages, setMessages] = useState<Msg[]>([
    { role: 'assistant', text: 'Ask me about renewals, spend, underused seats, or optimization ideas.' },
  ]);
  const [input, setInput] = useState('Which tools are expiring this month?');
  const [loading, setLoading] = useState(false);
  const endRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, loading]);

  return (
    <div className="grid grid-cols-3 gap-4">
      <div className="col-span-2 rounded-xl border bg-white">
        <div className="border-b p-4 flex items-center justify-between">
          <div className="font-semibold text-slate-900">AI Assistant</div>
          <button
            className="rounded-md border px-3 py-2 text-sm hover:bg-slate-50 disabled:opacity-50"
            disabled={loading}
            onClick={async () => {
              setLoading(true);
              try {
                const res = await api.post('/ai/optimize', { includeSpendHistory: false });
                setMessages((m) => [
                  ...m,
                  { role: 'assistant', text: `Optimization complete. Stored ${res.data.length} suggestion(s). Check the Dashboard insights panel.` },
                ]);
              } finally {
                setLoading(false);
              }
            }}
          >
            AI Optimizer
          </button>
        </div>

        <div className="h-[520px] overflow-auto p-4 space-y-3">
          {messages.map((m, idx) => (
            <div key={idx} className={m.role === 'user' ? 'flex justify-end' : 'flex justify-start'}>
              <div
                className={
                  m.role === 'user'
                    ? 'max-w-[80%] rounded-xl bg-slate-900 text-white px-4 py-2 text-sm'
                    : 'max-w-[80%] rounded-xl bg-slate-100 text-slate-900 px-4 py-2 text-sm'
                }
              >
                {m.text}
              </div>
            </div>
          ))}
          {loading ? (
            <div className="flex justify-start">
              <div className="max-w-[80%] rounded-xl bg-slate-100 text-slate-900 px-4 py-2 text-sm">Thinking…</div>
            </div>
          ) : null}
          <div ref={endRef} />
        </div>

        <form
          className="border-t p-3 flex gap-2"
          onSubmit={async (e) => {
            e.preventDefault();
            const text = input.trim();
            if (!text) return;
            setMessages((m) => [...m, { role: 'user', text }]);
            setInput('');
            setLoading(true);
            try {
              const res = await api.post('/ai/chat', { message: text });
              setMessages((m) => [...m, { role: 'assistant', text: res.data.text }]);
            } catch (err: any) {
              setMessages((m) => [...m, { role: 'assistant', text: err?.response?.data?.message ?? 'AI request failed.' }]);
            } finally {
              setLoading(false);
            }
          }}
        >
          <input
            className="flex-1 rounded-md border px-3 py-2 text-sm"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Ask a question…"
          />
          <button className="rounded-md bg-slate-900 px-3 py-2 text-sm text-white hover:bg-slate-800 disabled:opacity-50" disabled={loading}>
            Send
          </button>
        </form>
      </div>

      <div className="rounded-xl border bg-white p-4">
        <div className="font-semibold text-slate-900">Quick prompts</div>
        <div className="mt-3 space-y-2">
          {[
            'What is my total spend?',
            'Which tools are underutilized?',
            'Show me the renewals in the next 30 days.',
            'What are my biggest cost drivers?',
          ].map((p) => (
            <button key={p} className="w-full text-left rounded-md border px-3 py-2 text-sm hover:bg-slate-50" onClick={() => setInput(p)}>
              {p}
            </button>
          ))}
        </div>
        <div className="mt-5 text-xs text-slate-600">
          Rate limit: 20 requests/minute per user (backend enforced).
        </div>
      </div>
    </div>
  );
}

