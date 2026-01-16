# Art project for oøooeuvre

## ffmpeg commands
### Get frames from video with 24fps
ffmpeg -i output.mp4 -vf fps=24 /parsed_video/%04d.jpg
### Get video from frames with 24fps
ffmpeg -f image2 -framerate 24 -i /processed_frames/image%04d.jpg result.mov  
