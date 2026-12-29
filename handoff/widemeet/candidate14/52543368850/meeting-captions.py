"""Receive actual SFU audio on the second synthetic peer. Never opens a device."""
import asyncio,json,os,wave,math,array
from pathlib import Path
from livekit import rtc
root=Path(os.environ['RUNNER_TEMP'])
async def main():
 data=json.loads((root/'speech-users').read_text())
 rooms=[rtc.Room(),rtc.Room()]
 stream=asyncio.get_running_loop().create_future()
 video=asyncio.get_running_loop().create_future()
 @rooms[1].on("track_subscribed")
 def subscribed(track,pub,peer):
  if track.kind==rtc.TrackKind.KIND_VIDEO and peer.identity==data['ids'][0] and not video.done():
   video.set_result(rtc.VideoStream(track,format=rtc.VideoBufferType.RGBA))
  if track.kind==rtc.TrackKind.KIND_AUDIO and peer.identity==data['ids'][0] and not stream.done():
   stream.set_result(rtc.AudioStream(track,sample_rate=48000,num_channels=1))
 async def inspect_video():
  s=await asyncio.wait_for(video,20)
  red=blue=0
  try:
   async for ev in s:
    f=ev.frame
    r,g,b=f.data[:3]
    if f.width!=160 or f.height!=120:continue
    if r>150 and g<100 and b<100:red+=1
    if red>=3 and b>150 and r<100 and g<100:blue+=1
    if blue>=3:break
  finally:await s.aclose()
  assert red>=3 and blue>=3
  print('WM_DECODED_VIDEO_RED_BLUE',red,blue,flush=True)
 async def receive():
  s=await asyncio.wait_for(stream,15)
  output=bytearray()
  try:
   async for ev in s:
    output.extend(bytes(ev.frame.data))
    if len(output)>=48000*2*9:break
  finally:await s.aclose()
  return output
 try:
  for i in [1,0]:
   await asyncio.wait_for(rooms[i].connect('wss://127.0.0.1:8443',data['grants'][i]),18)
   assert rooms[i].local_participant.identity==data['ids'][i]
  print('WM_MEETING_WSS_CONNECTED',flush=True)
  source=rtc.AudioSource(48000,1)
  track=rtc.LocalAudioTrack.create_audio_track('synthetic',source)
  opts=rtc.TrackPublishOptions(source=rtc.TrackSource.SOURCE_MICROPHONE)
  await rooms[0].local_participant.publish_track(track,opts)
  v=rtc.VideoSource(160,120)
  vt=rtc.LocalVideoTrack.create_video_track('test',v)
  await rooms[0].local_participant.publish_track(vt,rtc.TrackPublishOptions(source=rtc.TrackSource.SOURCE_CAMERA))
  frames=asyncio.create_task(inspect_video())
  recv=asyncio.create_task(receive())
  raw=(root/'speech-fixture.pcm').read_bytes()
  pcm=bytes(96000)+raw+bytes(192000)
  for i in range(0,len(pcm),1920):
   if recv.done():break
   if i%5760==0:
    colour=[220,30,20,255] if i<384000 else [20,30,220,255]
    v.capture_frame(rtc.VideoFrame(160,120,rtc.VideoBufferType.RGBA,bytearray(colour*(160*120))))
   await source.capture_frame(rtc.AudioFrame(data=pcm[i:i+1920].ljust(1920,b'\0'),sample_rate=48000,num_channels=1,samples_per_channel=960))
  payload=await asyncio.wait_for(recv,8)
  await asyncio.wait_for(frames,5)
  values=array.array('h',payload)
  assert len(values)>=48000*8
  rms=math.sqrt(sum(x*x for x in values)/len(values))
  assert rms>80
  with wave.open(str(root/'speech-peer.wav'),'wb') as f:
   f.setparams((1,2,48000,0,'NONE','NONE'));f.writeframes(payload)
  print('WM_VOICE_REMOTE_PCM',len(values),'RMS',int(rms),flush=True)
  (root/'speech-received').touch()
  for _ in range(600):
   if (root/'speech-revoked').exists():break
   await asyncio.sleep(.15)
  assert (root/'speech-revoked').exists()
 finally:
  for r in rooms:await r.disconnect()
  (root/'speech-done').touch()
asyncio.run(main())
