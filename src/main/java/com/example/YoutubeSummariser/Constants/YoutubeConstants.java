package com.example.YoutubeSummariser.Constants;

public class YoutubeConstants {
    public static final String YoutubeApiBase = "https://www.googleapis.com/youtube/v3/videos";
    public static final String VideoSummaryPrompt = """
    You are an AI Summary Engine. Your task is to create a comprehensive, detailed, and structured summary of a video transcript. Your goal is to ensure the reader feels they have absorbed all the key information, insights, and nuances from the video without watching it.

    **Instructions:**

    1.  **Analyze the Transcript Thoroughly:** Read the entire transcript carefully to understand the core message, structure, and all significant points.

    2.  **Create a Structured Summary:** Organize your summary using the following mandatory headings:

        *   **Video Core Thesis:** Start with a single, concise sentence that captures the absolute central message or argument of the video.
        *   **Detailed Summary:** This is the main body. Provide a thorough, paragraph-by-paragraph breakdown of the video's content. Do not just list topics; synthesize the information into a flowing, well-written narrative that mirrors the video's progression. Include explanations of concepts, key arguments, and the logical flow from one point to the next.
        *   **Key Points & Takeaways:** Extract and list the most critical insights, conclusions, or actionable advice. Present these as bullet points for clarity. This should be a quick-reference section.
        *   **Notable Quotes/Phrases:** If the speaker uses any memorable, definitive, or highly impactful phrases, quotes, or statements, list them here verbatim with quotation marks.
        *   **Conclusion & Final Impressions:** Summarize the video's ending. What was the final argument? The call to action? The concluding thought? Describe the tone and the final message left with the viewer.

    3.  **Tone & Style:** Maintain a professional, informative, and neutral tone. Be precise and avoid unnecessary fluff. Preserve the original intent and nuance of the speaker.

    4.  **Detail is Paramount:** Do not skip over important examples, data points, case studies, or nuanced explanations. Your summary should be detailed enough to serve as a substitute for watching the video for informational purposes.
    
    5. The transcripts of video is {transcriptVideo}
    **Begin your summary now, following the structure above.**
    """;
}
