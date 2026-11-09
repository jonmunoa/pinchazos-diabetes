import { Sequence } from "remotion";
import { Audio } from "@remotion/media";
import { whoosh } from "@remotion/sfx";
import { TransitionSeries, linearTiming } from "@remotion/transitions";
import { fade } from "@remotion/transitions/fade";
import { slide } from "@remotion/transitions/slide";
import { Hook } from "./scenes/Hook";
import { Demo, DEMO_DURATION } from "./scenes/Demo";
import { Medico } from "./scenes/Medico";
import { Idiomas } from "./scenes/Idiomas";
import { Datos } from "./scenes/Datos";
import { Cierre } from "./scenes/Cierre";
import { EASE_IN_OUT } from "./theme";

const T = 14;
const timing = linearTiming({ durationInFrames: T, easing: EASE_IN_OUT });

const HOOK = 105;
const MEDICO = 160;
const IDIOMAS = 170;
const DATOS = 110;
const CIERRE = 170;

export const PRESENTACION_DURATION = HOOK + DEMO_DURATION + MEDICO + IDIOMAS + DATOS + CIERRE - 5 * T;

// Inicio de cada escena (donde empieza cada transición), para el "whoosh".
const WHOOSH_AT = (() => {
  const a: number[] = [];
  let end = HOOK;
  for (const d of [DEMO_DURATION, MEDICO, IDIOMAS, DATOS]) {
    a.push(end - T);
    end = end - T + d;
  }
  a.push(end - T);
  return a;
})();

export const Presentacion: React.FC = () => (
  <>
    <TransitionSeries>
      <TransitionSeries.Sequence name="Portada" durationInFrames={HOOK}>
        <Hook />
      </TransitionSeries.Sequence>
      <TransitionSeries.Transition presentation={fade()} timing={timing} />
      <TransitionSeries.Sequence name="App" durationInFrames={DEMO_DURATION}>
        <Demo />
      </TransitionSeries.Sequence>
      <TransitionSeries.Transition presentation={fade()} timing={timing} />
      <TransitionSeries.Sequence name="Médico" durationInFrames={MEDICO}>
        <Medico />
      </TransitionSeries.Sequence>
      <TransitionSeries.Transition presentation={slide({ direction: "from-right" })} timing={timing} />
      <TransitionSeries.Sequence name="Idiomas" durationInFrames={IDIOMAS}>
        <Idiomas />
      </TransitionSeries.Sequence>
      <TransitionSeries.Transition presentation={fade()} timing={timing} />
      <TransitionSeries.Sequence name="Datos" durationInFrames={DATOS}>
        <Datos />
      </TransitionSeries.Sequence>
      <TransitionSeries.Transition presentation={fade()} timing={timing} />
      <TransitionSeries.Sequence name="Cierre" durationInFrames={CIERRE}>
        <Cierre />
      </TransitionSeries.Sequence>
    </TransitionSeries>
    {WHOOSH_AT.map((f, i) => (
      <Sequence key={i} from={f} durationInFrames={45} layout="none">
        <Audio src={whoosh} volume={0.18} />
      </Sequence>
    ))}
  </>
);
