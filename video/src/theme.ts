import { Easing, useVideoConfig } from "remotion";
import { loadFont } from "@remotion/google-fonts/Manrope";

export const { fontFamily } = loadFont("normal", {
  weights: ["500", "600", "700", "800"],
  subsets: ["latin", "latin-ext"],
});

export const FPS = 30;
export const W = 1920;
export const H = 1080;

export const C = {
  ink: "#121C34",
  inkSoft: "#4A5873",
  burgundy: "#8A2846",
  burgundyDeep: "#5E1830",
  blush: "#FBE3EA",
  amber: "#B87A00",
  amberSoft: "#FFF3D6",
  sky1: "#EEF9FF",
  sky2: "#BFE8FA",
  sky3: "#86D3F2",
  white: "#FFFFFF",
  green: "#0E7A4F",
};

// Curvas de Emil: ease-out con pegada (entradas) y ease-in-out (movimiento en pantalla).
export const EASE_OUT = Easing.bezier(0.23, 1, 0.32, 1);
export const EASE_IN_OUT = Easing.bezier(0.77, 0, 0.175, 1);
export const SPRING = Easing.spring({ damping: 200 });

export const sec = (s: number) => Math.round(s * FPS);

/** Vertical (TikTok, 1080×1920) o apaisado (1920×1080). */
export const useIsVertical = () => {
  const { width, height } = useVideoConfig();
  return height > width;
};
