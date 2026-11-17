import { AbsoluteFill, interpolate, Sequence, staticFile, useCurrentFrame } from "remotion";
import { Audio, Video } from "@remotion/media";
import { ding, mouseClick } from "@remotion/sfx";
import { Backdrop } from "../ui/Backdrop";
import { Phone } from "../ui/Phone";
import { Reveal } from "../ui/Reveal";
import { Tap } from "../ui/Tap";
import { C, EASE_IN_OUT, EASE_OUT, fontFamily, useIsVertical } from "../theme";
import { useLang, useT } from "../i18n";

export const DEMO_DURATION = 606;

const A_FROM = 10;
const A_LEN = 235;
const B_FROM = 245;
const B_LEN = 355;

const clamp = { extrapolateLeft: "clamp", extrapolateRight: "clamp" } as const;
const fmt = (n: number, d = 1) => n.toFixed(d).replace(".", ",");

const Card: React.FC<{ children: React.ReactNode; at: number; out: number }> = ({ children, at, out }) => (
  <Reveal at={at} out={out} y={30} style={{ position: "absolute", left: 0, top: 0, width: "100%" }}>
    <div
      style={{
        background: "rgba(255,255,255,0.94)",
        borderRadius: 40,
        padding: "44px 52px 48px",
        boxShadow: "0 40px 80px -30px rgba(16,60,100,0.35), 0 0 0 1px rgba(255,255,255,0.7)",
      }}
    >
      {children}
    </div>
  </Reveal>
);

const Step: React.FC<{ n: number; text: string; at: number; end: number }> = ({ n, text, at, end }) => {
  const frame = useCurrentFrame();
  const inn = interpolate(frame, [at, at + 20], [0, 1], { ...clamp, easing: EASE_OUT });
  const active = interpolate(frame, [at, at + 8, end - 8, end], [0, 1, 1, 0], clamp);
  const done = interpolate(frame, [end - 8, end + 4], [0, 1], clamp);
  return (
    <div
      style={{
        display: "flex",
        alignItems: "center",
        gap: 28,
        opacity: inn * (0.55 + 0.45 * active),
        translate: `0px ${(1 - inn) * 26}px`,
        filter: `blur(${(1 - inn) * 6}px)`,
      }}
    >
      <div
        style={{
          width: 68,
          height: 68,
          borderRadius: 34,
          display: "grid",
          placeItems: "center",
          fontSize: 34,
          fontWeight: 800,
          background: done > 0.5 ? C.green : active > 0.5 ? C.burgundy : "rgba(18,28,52,0.1)",
          color: done > 0.5 || active > 0.5 ? C.white : C.inkSoft,
          boxShadow: active > 0.5 ? "0 12px 24px -8px rgba(138,40,70,0.55)" : "none",
          scale: String(1 + 0.1 * active),
        }}
      >
        {done > 0.5 ? "✓" : n}
      </div>
      <div style={{ fontSize: 52, fontWeight: 700, color: C.ink, letterSpacing: "-0.02em" }}>{text}</div>
    </div>
  );
};

const AverageCard: React.FC<{ at: number; out: number; swap: number }> = ({ at, out, swap }) => {
  const frame = useCurrentFrame();
  const t = useT();
  const f = (n: number, d = 1) => fmt(n, d).replace(",", t.decimal);
  const count = interpolate(frame, [at + 8, at + 38], [0, 31.7], { ...clamp, easing: EASE_OUT });
  const s = interpolate(frame, [swap, swap + 18], [0, 1], { ...clamp, easing: EASE_IN_OUT });
  const total = count + (37 - 31.7) * s;
  const fillIn = interpolate(frame, [at + 14, at + 50], [0, 1], { ...clamp, easing: EASE_OUT });
  const rap = (18.9 + (20.7 - 18.9) * s) * fillIn;
  const len = (12.9 + (16.4 - 12.9) * s) * fillIn;
  const sum = rap + len || 1;
  return (
    <Card at={at} out={out}>
      <div style={{ display: "flex", alignItems: "baseline", gap: 18 }}>
        <div style={{ fontSize: 132, fontWeight: 800, color: C.ink, letterSpacing: "-0.04em", fontVariantNumeric: "tabular-nums" }}>
          {f(total, total > 36.9 ? 0 : 1)}
          <span style={{ fontSize: 60, color: C.inkSoft, marginLeft: 10 }}>u</span>
        </div>
        <div style={{ fontSize: 40, fontWeight: 600, color: C.inkSoft }}>{t.perDay}</div>
      </div>
      <div style={{ marginTop: 34, height: 26, borderRadius: 13, background: "rgba(18,28,52,0.07)", display: "flex", overflow: "hidden" }}>
        <div style={{ width: `${(rap / sum) * 100}%`, background: C.burgundy }} />
        <div style={{ width: `${(len / sum) * 100}%`, background: C.amber }} />
      </div>
      <div style={{ marginTop: 28, display: "flex", gap: 64 }}>
        {[
          { c: C.burgundy, l: t.rapid, v: rap },
          { c: C.amber, l: t.basal, v: len },
        ].map((x) => (
          <div key={x.l}>
            <div style={{ display: "flex", alignItems: "center", gap: 12, fontSize: 32, fontWeight: 600, color: C.inkSoft }}>
              <span style={{ width: 18, height: 18, borderRadius: 9, background: x.c, display: "inline-block" }} />
              {x.l}
            </div>
            <div style={{ fontSize: 56, fontWeight: 800, color: C.ink, fontVariantNumeric: "tabular-nums", letterSpacing: "-0.02em" }}>
              {f(x.v)} u
            </div>
          </div>
        ))}
      </div>
    </Card>
  );
};

const DAYS = [27, 28, 29, 30, 31, 1, 2, 3, 4, 5, 6, 7, 8, 9];
const MISSED = new Set([7, 10]);

const BasalCard: React.FC<{ at: number; out: number }> = ({ at, out }) => {
  const frame = useCurrentFrame();
  const t = useT();
  const cap = interpolate(frame, [at + 56, at + 76], [0, 1], { ...clamp, easing: EASE_OUT });
  return (
    <Card at={at} out={out}>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "baseline" }}>
        <div style={{ fontSize: 48, fontWeight: 800, color: C.ink, letterSpacing: "-0.02em" }}>{t.basalTitle}</div>
        <div style={{ fontSize: 30, fontWeight: 600, color: C.inkSoft }}>{t.last14}</div>
      </div>
      <div style={{ display: "flex", justifyContent: "space-between", marginTop: 36 }}>
        {DAYS.map((d, i) => {
          const p = interpolate(frame, [at + 10 + i * 3, at + 22 + i * 3], [0, 1], { ...clamp, easing: EASE_OUT });
          const missed = MISSED.has(i);
          return (
            <div key={i} style={{ textAlign: "center", width: 46 }}>
              <div
                style={{
                  width: 40,
                  height: 40,
                  margin: "0 auto",
                  borderRadius: 20,
                  scale: String(0.4 + 0.6 * p),
                  opacity: p,
                  background: missed ? "transparent" : C.amber,
                  border: missed ? "5px solid #C0261A" : "none",
                  boxSizing: "border-box",
                }}
              />
              <div style={{ marginTop: 10, fontSize: 24, fontWeight: i === 13 ? 800 : 600, color: i === 13 ? C.ink : C.inkSoft, opacity: p }}>
                {d}
              </div>
            </div>
          );
        })}
      </div>
      <div style={{ opacity: cap, translate: `0px ${(1 - cap) * 14}px`, marginTop: 30 }}>
        <div style={{ fontSize: 46, fontWeight: 700, color: C.ink }}>{t.taken}</div>
        <div style={{ fontSize: 34, fontWeight: 700, color: "#C0261A", marginTop: 8 }}>{t.notTaken}</div>
      </div>
    </Card>
  );
};

// Datos de demostración, parecidos a los que enseña la app en el emulador.
const RAPIDA = [17, 19, 22, 18, 24, 20, 16, 21, 23, 18, 20, 25, 19, 22];
const LENTA = [16, 16, 16, 17, 16, 16, 17, 0, 16, 17, 0, 16, 17, 18];

const BarsCard: React.FC<{ at: number; out: number }> = ({ at, out }) => {
  const frame = useCurrentFrame();
  const t = useT();
  const max = 48;
  const chartH = 190;
  const lineIn = interpolate(frame, [at + 44, at + 66], [0, 1], { ...clamp, easing: EASE_OUT });
  return (
    <Card at={at} out={out}>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "baseline" }}>
        <div style={{ fontSize: 48, fontWeight: 800, color: C.ink, letterSpacing: "-0.02em" }}>{t.totalPerDay}</div>
        <div style={{ fontSize: 30, fontWeight: 600, color: C.inkSoft }}>{t.avg37}</div>
      </div>
      <div style={{ position: "relative", marginTop: 36, height: chartH, display: "flex", alignItems: "flex-end", justifyContent: "space-between" }}>
        {RAPIDA.map((r, i) => {
          const p = interpolate(frame, [at + 10 + i * 2, at + 34 + i * 2], [0, 1], { ...clamp, easing: EASE_OUT });
          const l = LENTA[i];
          return (
            <div key={i} style={{ width: 38, display: "flex", flexDirection: "column", justifyContent: "flex-end", height: chartH, gap: 2 }}>
              <div style={{ height: (r / max) * chartH * p, background: C.burgundy, borderRadius: "8px 8px 3px 3px" }} />
              <div style={{ height: (l / max) * chartH * p, background: C.amber, borderRadius: "3px 3px 8px 8px" }} />
            </div>
          );
        })}
        <div
          style={{
            position: "absolute",
            left: 0,
            right: 0,
            bottom: (37 / max) * chartH,
            borderTop: "3px dashed rgba(18,28,52,0.4)",
            opacity: lineIn,
            scale: `${lineIn} 1`,
            transformOrigin: "left",
          }}
        />
      </div>
      <div style={{ marginTop: 26, display: "flex", gap: 48, fontSize: 30, fontWeight: 600, color: C.inkSoft }}>
        <span>
          <span style={{ display: "inline-block", width: 18, height: 18, borderRadius: 9, background: C.burgundy, marginRight: 12 }} />
          {t.rapid}
        </span>
        <span>
          <span style={{ display: "inline-block", width: 18, height: 18, borderRadius: 9, background: C.amber, marginRight: 12 }} />
          {t.basal}
        </span>
      </div>
    </Card>
  );
};

export const Demo: React.FC = () => {
  const frame = useCurrentFrame();
  const v = useIsVertical();
  const t = useT();
  const lang = useLang();
  const phoneW = v ? 360 : 400;
  const scale = phoneW / 1080;
  const phoneIn = interpolate(frame, [0, 30], [0, 1], { ...clamp, easing: EASE_OUT });
  const float = Math.sin(frame / 38) * 6;
  const bIn = interpolate(frame, [B_FROM, B_FROM + 8], [0, 1], clamp);
  const head1Out = 230;
  const head2At = 244;
  const head2Out = 600;
  const tapsA: [number, number, number][] = [
    [413, 390, A_FROM + 38],
    [168, 390, A_FROM + 91],
    [743, 1631, A_FROM + 137],
    [540, 2000, A_FROM + 186],
  ];
  const tapsB: [number, number, number][] = [
    [540, 2230, B_FROM + 34],
    [660, 558, B_FROM + 88],
  ];
  const taps = [...tapsA, ...tapsB];
  const phoneH = (phoneW * 2400) / 1080 + 2 * Math.round(phoneW * 0.036);
  const phoneW2 = phoneW + 2 * Math.round(phoneW * 0.036);

  const cards = (
    <>
      <AverageCard at={300} out={386} swap={B_FROM + 88} />
      <BasalCard at={398} out={486} />
      <BarsCard at={498} out={head2Out - 6} />
    </>
  );

  return (
    <AbsoluteFill style={{ fontFamily }}>
      <Backdrop shift={120} />

      {/* Texto */}
      <div style={{ position: "absolute", left: v ? 80 : 150, top: 0, width: v ? 920 : 820, height: v ? 1920 : 1080 }}>
        {/* Parte 1: registrar */}
        <div style={{ position: "absolute", left: 0, right: 0, top: v ? 120 : 190 }}>
          <Reveal at={6} out={head1Out} y={40}>
            <div style={{ fontSize: v ? 92 : 104, fontWeight: 800, color: C.ink, letterSpacing: "-0.04em", lineHeight: 1.02, textAlign: v ? "center" : "left" }}>
              {t.demoT1a}
              <br />
              {t.demoT1b}<span style={{ color: C.burgundy }}>{t.demoT1c}</span>
            </div>
          </Reveal>
          {!v && (
            <Reveal at={0} out={head1Out - 4} y={0} dur={1}>
              <div style={{ marginTop: 74, display: "flex", flexDirection: "column", gap: 34 }}>
                <Step n={1} text={t.step1} at={34} end={128} />
                <Step n={2} text={t.step2} at={128} end={186} />
                <Step n={3} text={t.step3} at={186} end={232} />
              </div>
            </Reveal>
          )}
        </div>

        {/* Parte 2: informes */}
        <Reveal
          at={head2At}
          out={head2Out}
          y={40}
          style={{ position: "absolute", left: 0, right: 0, top: v ? 120 : 120 }}
        >
          <div style={{ fontSize: v ? 84 : 88, fontWeight: 800, color: C.ink, letterSpacing: "-0.04em", lineHeight: 1.04, textAlign: v ? "center" : "left" }}>
            {t.demoT2a}
            <br />
            {t.demoT2b}<span style={{ color: C.burgundy }}>{t.demoT2c}</span>
          </div>
        </Reveal>
        {!v && <div style={{ position: "absolute", left: 0, right: 0, top: 410 }}>{cards}</div>}
      </div>

      {/* Vertical: los pasos, de uno en uno, y las tarjetas bajo el móvil */}
      {v && (
        <>
          <div style={{ position: "absolute", left: 60, width: 960, top: 1250 }}>
            <Reveal at={0} out={head1Out - 4} y={0} dur={1}>
              <div style={{ position: "relative", height: 90 }}>
                {[
                  { n: 1, t: t.step1, a: 34, e: 128 },
                  { n: 2, t: t.step2, a: 128, e: 186 },
                  { n: 3, t: t.step3, a: 186, e: 232 },
                ].map((st) => {
                  const o = interpolate(frame, [st.a, st.a + 12, st.e - 8, st.e], [0, 1, 1, 0], clamp);
                  return (
                    <div
                      key={st.n}
                      style={{
                        position: "absolute",
                        inset: 0,
                        display: "flex",
                        alignItems: "center",
                        justifyContent: "center",
                        gap: 24,
                        opacity: o,
                        translate: `0px ${(1 - o) * 24}px`,
                        filter: `blur(${(1 - o) * 6}px)`,
                      }}
                    >
                      <div style={{ width: 72, height: 72, borderRadius: 36, background: C.burgundy, color: C.white, display: "grid", placeItems: "center", fontSize: 38, fontWeight: 800, boxShadow: "0 12px 24px -8px rgba(138,40,70,0.55)" }}>
                        {st.n}
                      </div>
                      <div style={{ fontSize: 58, fontWeight: 700, color: C.ink, letterSpacing: "-0.02em" }}>{st.t}</div>
                    </div>
                  );
                })}
              </div>
            </Reveal>
          </div>
          <div style={{ position: "absolute", left: (1080 - 900 * 0.8) / 2, top: 1235, width: 900, scale: "0.8", transformOrigin: "top left" }}>{cards}</div>
        </>
      )}

      {/* Móvil */}
      <div
        style={{
          position: "absolute",
          left: (v ? 540 : 1450) - phoneW2 / 2,
          top: (v ? 395 + phoneH / 2 : 540) - phoneH / 2 + (1 - phoneIn) * 150 + float,
          opacity: phoneIn,
          filter: `blur(${(1 - phoneIn) * 8}px)`,
        }}
      >
        <Phone width={phoneW}>
          <Sequence from={A_FROM} durationInFrames={A_LEN + 12} layout="none">
            <Video
              src={staticFile(`clips/a-${lang}.mp4`)}
              muted
              objectFit="cover"
              style={{ width: "100%", height: "100%", position: "absolute", inset: 0 }}
            />
          </Sequence>
          <div style={{ position: "absolute", inset: 0, opacity: bIn }}>
            <Sequence from={B_FROM} durationInFrames={B_LEN + 2} layout="none">
              <Video
                src={staticFile(`clips/b-${lang}.mp4`)}
                muted
                objectFit="cover"
                style={{ width: "100%", height: "100%", position: "absolute", inset: 0 }}
              />
            </Sequence>
          </div>
          {taps.map(([x, y, at], i) => (
            <Tap key={i} x={x} y={y} at={at} scale={scale} />
          ))}
        </Phone>
      </div>

      {taps.map(([, , at], i) => (
        <Sequence key={i} from={at} durationInFrames={20} layout="none">
          <Audio src={mouseClick} volume={0.35} />
        </Sequence>
      ))}
      <Sequence from={A_FROM + 190} durationInFrames={40} layout="none">
        <Audio src={ding} volume={0.3} />
      </Sequence>
    </AbsoluteFill>
  );
};
