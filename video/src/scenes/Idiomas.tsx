import { AbsoluteFill, Img, interpolate, staticFile, useCurrentFrame } from "remotion";
import { Backdrop } from "../ui/Backdrop";
import { Phone } from "../ui/Phone";
import { Reveal } from "../ui/Reveal";
import { C, EASE_OUT, fontFamily } from "../theme";

const clamp = { extrapolateLeft: "clamp", extrapolateRight: "clamp" } as const;

const LANGS = [
  { code: "es", name: "Español" },
  { code: "en", name: "English" },
  { code: "ca", name: "Català" },
  { code: "eu", name: "Euskara" },
  { code: "gl", name: "Galego" },
  { code: "fr", name: "Français" },
  { code: "de", name: "Deutsch" },
  { code: "it", name: "Italiano" },
  { code: "pt", name: "Português" },
];

const STEP = 13;
const START = 22;

export const Idiomas: React.FC = () => {
  const frame = useCurrentFrame();
  const phoneIn = interpolate(frame, [0, 26], [0, 1], { ...clamp, easing: EASE_OUT });
  const idx = Math.min(LANGS.length - 1, Math.max(0, Math.floor((frame - START) / STEP)));
  const PW = 360;
  return (
    <AbsoluteFill style={{ fontFamily }}>
      <Backdrop shift={700} />
      <div style={{ position: "absolute", left: 150, top: 330, width: 700 }}>
        <Reveal at={4} y={40}>
          <div style={{ fontSize: 120, fontWeight: 800, color: C.ink, letterSpacing: "-0.045em", lineHeight: 1.0 }}>
            En tu
            <br />
            <span style={{ color: C.burgundy }}>idioma.</span>
          </div>
        </Reveal>
        <Reveal at={20} y={24} style={{ marginTop: 40 }}>
          <div style={{ fontSize: 44, fontWeight: 600, color: C.inkSoft, lineHeight: 1.3 }}>
            Nueve idiomas: el de tu móvil
            <br />
            o el que prefieras.
          </div>
        </Reveal>
      </div>

      <div
        style={{
          position: "absolute",
          left: 1150 - (PW + 26) / 2,
          top: 540 - ((PW * 2400) / 1080 + 26) / 2 + (1 - phoneIn) * 120,
          opacity: phoneIn,
          filter: `blur(${(1 - phoneIn) * 8}px)`,
        }}
      >
        <Phone width={PW}>
          {LANGS.map((l, i) => {
            const on = interpolate(frame, [START + i * STEP - 2, START + i * STEP + 2], [0, 1], clamp);
            const off = i === LANGS.length - 1 ? 0 : interpolate(frame, [START + (i + 1) * STEP - 2, START + (i + 1) * STEP + 2], [0, 1], clamp);
            return (
              <Img
                key={l.code}
                src={staticFile(`langs/${l.code}.png`)}
                style={{ position: "absolute", inset: 0, width: "100%", height: "100%", opacity: i === 0 ? 1 - off : on * (1 - off) }}
              />
            );
          })}
        </Phone>
      </div>

      <div style={{ position: "absolute", left: 1470, top: 540 - (LANGS.length * 84) / 2, width: 380 }}>
        {LANGS.map((l, i) => {
          const a = interpolate(frame, [START + i * STEP - 2, START + i * STEP + 6], [0, 1], clamp);
          const b = i === LANGS.length - 1 ? 0 : interpolate(frame, [START + (i + 1) * STEP - 2, START + (i + 1) * STEP + 6], [0, 1], clamp);
          const active = idx === i ? Math.min(a, 1 - b) : 0;
          const inn = interpolate(frame, [10 + i * 3, 28 + i * 3], [0, 1], { ...clamp, easing: EASE_OUT });
          return (
            <div
              key={l.code}
              style={{
                height: 84,
                display: "flex",
                alignItems: "center",
                gap: 20,
                opacity: inn * (0.5 + 0.5 * active),
                translate: `${(1 - inn) * 30}px 0px`,
                scale: String(1 + 0.06 * active),
                transformOrigin: "left center",
              }}
            >
              <div
                style={{
                  width: 14,
                  height: 14,
                  borderRadius: 7,
                  background: C.burgundy,
                  opacity: 0.25 + 0.75 * active,
                  scale: String(1 + 0.6 * active),
                }}
              />
              <div style={{ fontSize: 50, fontWeight: active > 0.5 ? 800 : 600, color: active > 0.5 ? C.burgundy : C.ink, letterSpacing: "-0.02em" }}>
                {l.name}
              </div>
            </div>
          );
        })}
      </div>
    </AbsoluteFill>
  );
};
