import { AbsoluteFill, useCurrentFrame, useVideoConfig } from "remotion";
import { C } from "../theme";

/** Fondo del vídeo: el cielo de la cabecera de Play, con luz que se mueve despacio. */
export const Backdrop: React.FC<{ dark?: boolean; shift?: number }> = ({ dark = false, shift = 0 }) => {
  const frame = useCurrentFrame() + shift;
  const t = frame / 90;
  const { width, height } = useVideoConfig();
  const kx = width / 1920;
  const ky = height / 1080;
  const kr = Math.max(kx, ky);
  const blob = (cx0: number, cy0: number, r0: number, color: string, ph: number) => {
    const cx = cx0 * kx;
    const cy = cy0 * ky;
    const r = r0 * kr;
    return (
    <div
      style={{
        position: "absolute",
        left: cx + Math.sin(t + ph) * 70 - r,
        top: cy + Math.cos(t * 0.8 + ph) * 50 - r,
        width: r * 2,
        height: r * 2,
        borderRadius: "50%",
        background: `radial-gradient(circle, ${color} 0%, rgba(255,255,255,0) 68%)`,
        filter: "blur(10px)",
      }}
    />
    );
  };
  return (
    <AbsoluteFill
      style={{
        background: dark
          ? `linear-gradient(135deg, ${C.burgundyDeep}, #2a0b19)`
          : `linear-gradient(135deg, ${C.sky1} 0%, ${C.sky2} 62%, ${C.sky3} 130%)`,
        overflow: "hidden",
      }}
    >
      {dark ? (
        <>
          {blob(300, 200, 520, "rgba(214,90,130,0.35)", 0)}
          {blob(1650, 900, 560, "rgba(138,40,70,0.5)", 2)}
        </>
      ) : (
        <>
          {blob(260, 140, 560, "rgba(255,255,255,0.95)", 0)}
          {blob(1700, 880, 600, "rgba(120,210,245,0.75)", 2)}
          {blob(1050, 1150, 420, "rgba(251,227,234,0.65)", 4)}
        </>
      )}
    </AbsoluteFill>
  );
};
