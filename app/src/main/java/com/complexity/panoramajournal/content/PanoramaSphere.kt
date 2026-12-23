package com.complexity.panoramajournal.content

import android.util.Log
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.LoadType
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Place l'utilisateur au centre d'un panorama 360° : une sphère de 5 m, image plaquée à
 * l'intérieur, en fondu sur la pièce. Panoramas : assets/panoramas/<id>.jpg (déjà préparés
 * pour la sphère du SDK PICO : transposés et décalés d'un quart de tour).
 * Toutes les opérations sur les entités se font sur le thread principal.
 */
internal const val EYE_HEIGHT = 1.5f

class PanoramaSphere {
    private var entity: Entity? = null
    private var material: UnlitMaterial? = null
    private val textures = HashMap<String, TextureResource>()
    private var fade: Job? = null
    private var opacity = 0f

    var current: String? = null
        private set

    fun attach(root: Entity) {
        val material = UnlitMaterial.create(BlendingMode.FADE).apply {
            setCullingMode(MaterialCullingMode.FRONT) // on regarde l'intérieur de la sphère
            setBaseColor(Color4(1f, 1f, 1f, 1f))
            setOpacity(0f)
        }
        val sphere = ModelEntity(MeshResource.createSphere(RADIUS), material)
        sphere.components[TransformComponent::class.java]?.setPosition(Vector3(0f, EYE_HEIGHT, 0f))
        sphere.enabled = false
        root.addChild(sphere)
        this.entity = sphere
        this.material = material
    }

    /** Fondu vers le panorama [name] ; garde le panorama actuel si son panorama manque. */
    fun show(name: String, scope: CoroutineScope) {
        val material = material ?: return
        val texture = textureFor(name) ?: textureFor(FALLBACK) ?: return
        if (current == name && opacity > 0.99f) return
        fade?.cancel()
        fade = scope.launch {
            if (opacity > 0f) animateTo(0f)        // fondu au noir du panorama précédent
            material.setBaseColorTexture(texture)
            entity?.enabled = true
            current = name
            animateTo(1f)
        }
    }

    fun hide(scope: CoroutineScope) {
        if (current == null) return
        fade?.cancel()
        fade = scope.launch {
            animateTo(0f)
            entity?.enabled = false
            current = null
        }
    }

    fun close() {
        fade?.cancel()
        textures.clear()
        entity = null
        material = null
        current = null
    }

    private fun textureFor(name: String): TextureResource? =
        textures[name] ?: try {
            TextureResource.load("panoramas/$name.jpg", LoadType.FROM_ASSETS).also { textures[name] = it }
        } catch (failure: Exception) {
            Log.w(TAG, "Panorama manquant : $name", failure)
            null
        }

    private suspend fun animateTo(target: Float) {
        val start = opacity
        val steps = (FADE_MS / FRAME_MS).toInt()
        for (i in 1..steps) {
            opacity = start + (target - start) * i / steps
            material?.setOpacity(opacity)
            delay(FRAME_MS)
        }
    }

    private companion object {
        const val TAG = "PanoramaJournal"
        const val RADIUS = 5f
        const val FALLBACK = "lavender_field"
        const val FADE_MS = 700L
        const val FRAME_MS = 16L
    }
}
