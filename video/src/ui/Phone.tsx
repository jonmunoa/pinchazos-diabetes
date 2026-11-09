import { CSSProperties } from "react";

/** Un móvil Android con marco oscuro. `width` es el ancho de la pantalla; la grabación es 1080×2400. */
export const Phone: React.FC<{ width: number; children: React.ReactNode; style?: CSSProperties }> = ({
  width,
  children,
  style,
}) => {
  const h = (width * 2400) / 1080;
  const bez = Math.round(width * 0.036);
  const r = width * 0.1;
  return (
    <div
      style={{
        width: width + bez * 2,
        height: h + bez * 2,
        padding: bez,
        boxSizing: "border-box",
        borderRadius: r + bez,
        background: "linear-gradient(150deg, #2e3856 0%, #10172b 55%, #1b2340 100%)",
        boxShadow:
          "0 70px 120px -30px rgba(16,50,90,0.55), 0 24px 48px -12px rgba(16,50,90,0.35), inset 0 0 0 2px rgba(255,255,255,0.09), inset 0 2px 0 rgba(255,255,255,0.18)",
        position: "relative",
        ...style,
      }}
    >
      <div
        style={{
          width,
          height: h,
          borderRadius: r,
          overflow: "hidden",
          position: "relative",
          background: "#f4f6fb",
        }}
      >
        {children}
        {/* cámara */}
        <div
          style={{
            position: "absolute",
            left: "50%",
            top: width * 0.03,
            width: width * 0.034,
            height: width * 0.034,
            marginLeft: -width * 0.017,
            borderRadius: "50%",
            background: "#05070d",
            boxShadow: "0 0 0 2px rgba(255,255,255,0.05)",
          }}
        />
        {/* reflejo */}
        <div
          style={{
            position: "absolute",
            inset: 0,
            background: "linear-gradient(118deg, rgba(255,255,255,0.14) 0%, rgba(255,255,255,0) 28%)",
            pointerEvents: "none",
          }}
        />
      </div>
    </div>
  );
};
