import { AbsoluteFill, interpolate, useCurrentFrame } from "remotion";
import { Backdrop } from "../ui/Backdrop";
import { Reveal } from "../ui/Reveal";
import { C, EASE_OUT, fontFamily, useIsVertical } from "../theme";
import { useT } from "../i18n";

const clamp = { extrapolateLeft: "clamp", extrapolateRight: "clamp" } as const;

// El texto real que genera "Compartir" en Informes (7 días, datos de demostración).
const LINES: { t: string; bold?: boolean; dim?: boolean; gap?: boolean }[] = [
  { t: "Pinchazos · 7 días (3/11 – 9/11)", bold: true },
  { t: "Total al día de media: 31,7 u (rápida 18,9 u · lenta 12,9 u)" },
  { t: "La media no cuenta hoy, que aún no ha terminado." },
  { t: "Pinchazos: 23" },
  { t: "Insulina lenta: puesta 12 de 14 días" },
  { t: "Apuntado con Pinchazos. Solo son pinchazos de insulina, no incluye glucosa.", dim: true, gap: true },
];

export const Medico: React.FC = () => {
  const frame = useCurrentFrame();
  const v = useIsVertical();
  const t = useT();
  const card = interpolate(frame, [4, 30], [0, 1], { ...clamp, easing: EASE_OUT });
  const send = interpolate(frame, [104, 114, 126], [0, 1, 0], clamp);
  const sent = interpolate(frame, [118, 134], [0, 1], { ...clamp, easing: EASE_OUT });
  return (
    <AbsoluteFill style={{ fontFamily }}>
      <Backdrop shift={400} />
      <div style={{ position: "absolute", left: v ? 80 : 150, top: v ? 150 : 250, width: v ? 920 : 760, textAlign: v ? "center" : "left" }}>
        <Reveal at={4} y={40}>
          <div style={{ fontSize: 100, fontWeight: 800, color: C.ink, letterSpacing: "-0.04em", lineHeight: 1.1 }}>
            {t.medT1}
            <br />
            {t.medT2}
            <br />
            <span style={{ color: C.burgundy }}>{t.medT3}</span>
          </div>
        </Reveal>
        <Reveal at={22} y={24} style={{ marginTop: 44 }}>
          <div style={{ fontSize: 44, fontWeight: 600, color: C.inkSoft, letterSpacing: "-0.01em", lineHeight: 1.3 }}>
            {t.medSub}
          </div>
        </Reveal>
      </div>

      <div
        style={{
          position: "absolute",
          left: v ? 70 : 1000,
          top: v ? 760 : 190,
          width: v ? 940 : 780,
          opacity: card,
          translate: `0px ${(1 - card) * 70}px`,
          scale: String(0.96 + card * 0.04),
          filter: `blur(${(1 - card) * 8}px)`,
          background: "rgba(255,255,255,0.96)",
          borderRadius: 44,
          padding: "40px 48px 44px",
          boxShadow: "0 60px 110px -30px rgba(16,60,100,0.45), 0 0 0 1px rgba(255,255,255,0.8)",
        }}
      >
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 30 }}>
          <div style={{ fontSize: 38, fontWeight: 800, color: C.ink, letterSpacing: "-0.02em" }}>{t.share}</div>
          <div
            style={{
              fontSize: 30,
              fontWeight: 700,
              color: C.white,
              background: C.burgundy,
              padding: "12px 30px",
              borderRadius: 40,
              scale: String(1 - 0.05 * send),
              opacity: 1 - sent * 0.25,
              boxShadow: "0 12px 24px -10px rgba(138,40,70,0.6)",
            }}
          >
            {sent > 0.5 ? t.sent : t.send}
          </div>
        </div>
        <div style={{ borderTop: "2px solid rgba(18,28,52,0.08)", paddingTop: 30 }}>
          {LINES.map((l, i) => ({ ...l, t: t.summary[i] })).map((l, i) => (
            <Reveal key={i} at={30 + i * 11} dur={18} y={16} style={{ marginTop: l.gap ? 30 : 14 }}>
              <div
                style={{
                  fontSize: l.dim ? 27 : 33,
                  fontWeight: l.bold ? 800 : 600,
                  color: l.dim ? C.inkSoft : C.ink,
                  lineHeight: 1.32,
                  letterSpacing: "-0.005em",
                }}
              >
                {l.t}
              </div>
            </Reveal>
          ))}
        </div>
      </div>
    </AbsoluteFill>
  );
};
