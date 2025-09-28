package com.example.aplicaciondecmaraconpersistencia.view

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicaciondecmaraconpersistencia.databinding.FotoItemBinding
import com.example.aplicaciondecmaraconpersistencia.model.Foto
import java.io.InputStream

class FotoAdapter(private var fotos: List<Foto>) :
    RecyclerView.Adapter<FotoAdapter.FotoViewHolder>() {

    inner class FotoViewHolder(val binding: FotoItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FotoViewHolder {
        val binding = FotoItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FotoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FotoViewHolder, position: Int) {
        val foto = fotos[position]

        val inputStream: InputStream? = holder.itemView.context.contentResolver.openInputStream(foto.uri)
        inputStream?.let {
            val bitmap = BitmapFactory.decodeStream(it)
            holder.binding.imgFoto.setImageBitmap(bitmap)
            it.close()
        }

        holder.binding.tvFechaHora.text = foto.fechaHora
        holder.binding.tvUbicacion.text = "Lat: ${foto.latitud}, Lon: ${foto.longitud}"
    }

    override fun getItemCount(): Int = fotos.size

    fun actualizarLista(nuevaLista: List<Foto>) {
        fotos = nuevaLista
        notifyDataSetChanged()
    }
}
