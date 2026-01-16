package com.example.kavach.data

object BlockedAppConstants {
  val BLOCKED_PACKAGES =
          setOf(
                  // Messaging
                  "org.telegram.messenger", // Telegram

                  // Video / Streaming
                  "com.mxtech.videoplayer.ad", // MX Player
                  "com.mxtech.videoplayer.pro", // MX Player Pro
                  "cdi.videostreaming.app", // Ullu
                  "com.amazon.avod.thirdpartyclient", // Prime Video
                  "com.balaji.alt", // Altt

                  // Shopping / Fashion
                  "com.zivame.consumer", // Zivame
                  "com.fsn.nykaafashion", // Nykaa Fashion
                  "com.ipragmatech.clovia.shop", // Nykaa Clovia
                  "com.urbanic", // Urbanic

                  // Social / Live / Short Video
                  "com.superlive.liveapp", // SuperLive
                  "com.jmvas.jagmee", // Jagmee
                  "com.funtech.funxd", // FunXD
                  "com.zee5.hipi", // Hipi
                  "com.sgiggle.production", // Tango
                  "sg.bigo.live", // Bigo Live
                  "com.funnypuri.client", // Zili
                  "com.eterno.shortvideos", // Josh
                  "com.eterno.shortvideos.lite", // Josh Lite
                  "in.mohalla.video", // Moj
                  "com.next.innovation.takatak", // Moj Lite / Takatak
                  "com.next.innovation.takatak.lite", // MX Takatak Lite
                  "io.chingari.app" // Chingari
          )
}
