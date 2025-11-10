"use client"

import { motion, MotionProps } from "motion/react"

import { cn } from "@/lib/utils"

interface LineShadowTextProps
  extends Omit<React.HTMLAttributes<HTMLElement>, keyof MotionProps>,
    MotionProps {
  shadowColor?: string
  darkShadowColor?: string
  as?: React.ElementType
}

export function LineShadowText({
  children,
  shadowColor = "black",
  darkShadowColor,
  className,
  as: Component = "span",
  ...props
}: LineShadowTextProps) {
  const MotionComponent = motion.create(Component)
  const content = typeof children === "string" ? children : null

  if (!content) {
    throw new Error("LineShadowText only accepts string content")
  }

  const style = {
    "--shadow-color": shadowColor,
    ...(darkShadowColor && { "--shadow-color-dark": darkShadowColor }),
  } as React.CSSProperties

  return (
    <MotionComponent
      style={style}
      className={cn(
        "relative z-0 inline-flex",
        "after:absolute after:top-[0.07em] after:left-[0.07em] after:content-[attr(data-text)]",
        darkShadowColor
          ? "after:bg-[linear-gradient(45deg,transparent_45%,var(--shadow-color)_45%,var(--shadow-color)_55%,transparent_0)] dark:after:bg-[linear-gradient(45deg,transparent_45%,var(--shadow-color-dark)_45%,var(--shadow-color-dark)_55%,transparent_0)]"
          : "after:bg-[linear-gradient(45deg,transparent_45%,var(--shadow-color)_45%,var(--shadow-color)_55%,transparent_0)]",
        "after:-z-10 after:bg-[length:0.07em_0.07em] after:bg-clip-text after:text-transparent",
        "after:animate-line-shadow",
        className
      )}
      data-text={content}
      {...props}
    >
      {content}
    </MotionComponent>
  )
}
