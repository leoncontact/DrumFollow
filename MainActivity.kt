package com.example.drumfollow

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.*
import android.net.Uri
import android.os.Bundle
import android.os.Process
import android.view.Gravity
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlin.concurrent.thread
import kotlin.math.sqrt

class MainActivity : Activity() {
 private var player: MediaPlayer? = null
 private var audioUri: Uri? = null
 @Volatile private var listening = false
 private var recorder: AudioRecord? = null
 private var bpm = 0.0
 private var lastHit = 0L
 private val intervals = mutableListOf<Long>()
 private lateinit var status: TextView
 private lateinit var bpmText: TextView

 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val layout = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(24,24,24,24) }
  layout.addView(TextView(this).apply { text="DRUM FOLLOW PLAYER"; textSize=24f; gravity=Gravity.CENTER })
  status=TextView(this).apply { text="Escolha uma música MP3/WAV"; textSize=16f; gravity=Gravity.CENTER }
  bpmText=TextView(this).apply { text="BPM detectado: --"; textSize=22f; gravity=Gravity.CENTER }
  layout.addView(status); layout.addView(bpmText)
  layout.addView(btn("Selecionar áudio") { pickAudio() })
  layout.addView(btn("▶ Tocar / Pausar") { togglePlayback() })
  layout.addView(btn("🎤 Detectar ritmo pelo microfone") { toggleMic() })
  layout.addView(btn("Aplicar BPM à música (base 100)") { applyTempo() })
  layout.addView(btn("Parar") { stopAll() })
  layout.addView(TextView(this).apply { text="\nProtótipo: detecta picos de volume, não batidas musicais de forma inteligente. Ajustar velocidade também altera o tom."; textSize=13f })
  setContentView(layout)
 }
 private fun btn(label:String, action:()->Unit)=Button(this).apply { text=label; setOnClickListener { action() } }
 private fun pickAudio() {
  startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type="audio/*" },100)
 }
 @Deprecated("Simple Android document-picker callback")
 override fun onActivityResult(req:Int, result:Int, data:Intent?) {
  super.onActivityResult(req,result,data)
  if(req==100 && result==RESULT_OK && data?.data!=null) {
   audioUri=data.data; player?.release()
   player=MediaPlayer().apply {
    setDataSource(this@MainActivity,audioUri!!)
    setOnPreparedListener { status.text="Áudio carregado." }
    setOnErrorListener { _,_,_-> status.text="Erro ao abrir áudio."; true }
    prepareAsync()
   }; status.text="Carregando..."
  }
 }
 private fun togglePlayback() {
  val p=player ?: run { Toast.makeText(this,"Selecione o áudio primeiro.",Toast.LENGTH_SHORT).show(); return }
  if(p.isPlaying) p.pause() else p.start()
 }
 private fun toggleMic() {
  if(listening) { listening=false; try{recorder?.stop()}catch(_:Exception){}; recorder?.release(); recorder=null; status.text="Detecção parada."; return }
  if(ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED) {
   ActivityCompat.requestPermissions(this,arrayOf(Manifest.permission.RECORD_AUDIO),200); return
  }
  val rate=44100
  val size=AudioRecord.getMinBufferSize(rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT)
  if(size<=0) { status.text="Microfone indisponível."; return }
  recorder=AudioRecord(MediaRecorder.AudioSource.MIC,rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,size*2)
  if(recorder?.state!=AudioRecord.STATE_INITIALIZED) { status.text="Falha ao iniciar microfone."; recorder?.release(); recorder=null; return }
  listening=true; recorder?.startRecording(); status.text="Ouvindo: toque bateria por alguns segundos."
  thread {
   Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
   val buf=ShortArray(1024); var prev=0.0
   while(listening) {
    val n=recorder?.read(buf,0,buf.size) ?: 0
    if(n>0) {
     var sum=0.0; for(i in 0 until n) { val v=buf[i].toDouble(); sum+=v*v }
     val rms=sqrt(sum/n); val now=System.currentTimeMillis()
     if(rms>1800 && rms>prev*1.55 && now-lastHit>230) {
      if(lastHit>0) { val d=now-lastHit; if(d in 250..1500) { intervals.add(d); if(intervals.size>8) intervals.removeAt(0); bpm=60000.0/intervals.average(); runOnUiThread { bpmText.text="BPM detectado: ${bpm.toInt()}" } } }
      lastHit=now
     }; prev=rms
    }
   }
  }
 }
 private fun applyTempo() {
  val p=player
  if(p==null || bpm<=0) { Toast.makeText(this,"Carregue áudio e detecte BPM.",Toast.LENGTH_SHORT).show(); return }
  try { val speed=(bpm/100.0).coerceIn(0.5,2.0).toFloat(); p.playbackParams=PlaybackParams().setSpeed(speed).setPitch(1f); status.text="Velocidade aplicada: %.2fx".format(speed) }
  catch(_:Exception) { status.text="Não foi possível ajustar a velocidade." }
 }
 private fun stopAll() { listening=false; try{recorder?.stop()}catch(_:Exception){}; recorder?.release(); recorder=null; player?.pause(); player?.seekTo(0); status.text="Parado." }
 override fun onDestroy() { listening=false; try{recorder?.stop()}catch(_:Exception){}; recorder?.release(); player?.release(); super.onDestroy() }
}
