'use client'

import { useEffect } from 'react'

export const ChatBot = () => {
    useEffect(() => {
        // Create script element
        const script = document.createElement('script')
        script.src = 'https://app.livechatai.com/embed.js'
        script.setAttribute('data-id', 'cmhgmv0cg0016lf04cjzsomal')
        script.async = true
        script.defer = true

        // Append to document
        document.body.appendChild(script)

        // Cleanup function to remove script when component unmounts
        return () => {
            document.body.removeChild(script)
        }
    }, [])

    // This component doesn't render anything visible
    return null
}