import { AbsoluteFill, Img, interpolate, staticFile, useCurrentFrame } from "remotion";
import { Backdrop } from "../ui/Backdrop";
import { Reveal } from "../ui/Reveal";
import { C, EASE_OUT, fontFamily, useIsVertical } from "../theme";
import { useT } from "../i18n";

export const Hook: React.FC = () => {
  const frame = useCurrentFrame();
  const v = useIsVertical();
  const t = useT();
  const fs = v ? 118 : 150;
  const icon = interpolate(frame, [0, 26], [0, 1], { extrapolateRight: "clamp", easing: EASE_OUT });
  const swoosh = interpolate(frame, [46, 74], [0, 1], { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: EASE_OUT });
  return (
    <AbsoluteFill style={{ fontFamily }}>
      <Backdrop />
      <AbsoluteFill style={{ alignItems: "center", justifyContent: "center" }}>
        <div style={{ textAlign: "center" }}>
          <div
            style={{
              width: 168,
              height: 168,
              margin: "0 auto 56px",
              borderRadius: 40,
              overflow: "hidden",
              opacity: icon,
              scale: String(0.82 + icon * 0.18),
              filter: `blur(${(1 - icon) * 10}px)`,
              boxShadow: "0 40px 70px -20px rgba(16,90,140,0.55), 0 0 0 1px rgba(255,255,255,0.5)",
            }}
          >
            <Img src={staticFile("icono.png")} style={{ width: "100%", height: "100%" }} />
          </div>
          <Reveal at={12} y={44}>
            <div style={{ fontSize: fs, fontWeight: 800, color: C.ink, letterSpacing: "-0.04em", lineHeight: 1.0 }}>
              {t.hookL1}
            </div>
          </Reveal>
          <Reveal at={22} y={44}>
            <div
              style={{
                fontSize: fs,
                fontWeight: 800,
                color: C.burgundy,
                letterSpacing: "-0.04em",
                lineHeight: 1.04,
                position: "relative",
                display: "inline-block",
              }}
            >
              {t.hookL2}
              <svg
                viewBox="0 0 900 40"
                width="100%"
                height="40"
                preserveAspectRatio="none"
                style={{ position: "absolute", left: 0, bottom: -48 }}
              >
                <path
                  d="M6 26 C 190 4, 420 36, 620 14 S 850 10, 894 20"
                  fill="none"
                  stroke={C.burgundy}
                  strokeWidth="10"
                  strokeLinecap="round"
                  strokeOpacity="0.38"
                  strokeDasharray="1000"
                  strokeDashoffset={1000 - swoosh * 1000}
                />
              </svg>
            </div>
          </Reveal>
          <Reveal at={58} y={24} style={{ marginTop: 64 }}>
            <div style={{ fontSize: v ? 48 : 46, fontWeight: 600, color: C.inkSoft, letterSpacing: "-0.01em" }}>
              {t.hookSub}
            </div>
          </Reveal>
        </div>
      </AbsoluteFill>
    </AbsoluteFill>
  );
};
