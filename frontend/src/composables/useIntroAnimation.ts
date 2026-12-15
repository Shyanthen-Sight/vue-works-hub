import { watch, nextTick, onBeforeUnmount, type Ref } from 'vue'
import gsap from 'gsap'
import { SplitText } from 'gsap/SplitText'

gsap.registerPlugin(SplitText)

/**
 * 左侧文案的 MotionKit Text Skew-In 入场动效。
 * 由外部传入的 ready 信号触发（通常是背景就绪后），动画只在那时播放一次。
 * 元素 ref 由页面创建并传入，模板照常绑定即可。
 */
export function useIntroAnimation(
  ready: Ref<boolean>,
  titleRef: Ref<HTMLElement | null>,
  subtitleRef: Ref<HTMLElement | null>,
) {
  let splitInstances: SplitText[] = []
  let timeline: ReturnType<typeof gsap.timeline> | null = null

  function play(): void {
    if (!titleRef.value || !subtitleRef.value) return
    const titleSplit = new SplitText(titleRef.value, { type: 'chars' })
    const subtitleSplit = new SplitText(subtitleRef.value, { type: 'chars' })
    splitInstances = [titleSplit, subtitleSplit]

    timeline = gsap.timeline()
    timeline
      .from(titleSplit.chars, {
        x: -120,
        skewX: 15,
        opacity: 0,
        duration: 0.8,
        stagger: 0.04,
        ease: 'power3.out',
      })
      .from(
        subtitleSplit.chars,
        {
          x: -120,
          skewX: 15,
          opacity: 0,
          duration: 1.5,
          stagger: 0.04,
          ease: 'power3.out',
        },
        '-=1.2',
      )
  }

  // ready为true时播放
  watch(
    ready,
    (value) => {
      if (value) nextTick(play)
    },
    { immediate: true },
  )

  onBeforeUnmount(() => {
    timeline?.kill()
    splitInstances.forEach((split) => split.revert())
  })
}
