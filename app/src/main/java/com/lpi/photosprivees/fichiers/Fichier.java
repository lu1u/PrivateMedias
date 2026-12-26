package com.lpi.photosprivees.fichiers;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/***
 * Classe abstraite pour gerer de la meme facon les differents fichiers:
 * - fichier dans l'espace principal
 * - fichier dans l'espace externe
 * - fichier crypte
 */
public abstract class Fichier
{
	public static final int BUFFER_READ = 8192;
	protected File _file;
//	protected InputStream _inputStream;
//	protected OutputStream _outputStream;

	public enum MODE
	{MODE_NONINITIALISE, MODE_READ, MODE_WRITE}

	;
	protected MODE _mode = MODE.MODE_NONINITIALISE;

	// Creation de fichier
	public void create(@NonNull final String path) throws Exception
	{
		_file = new File(path);
		_mode = MODE.MODE_WRITE;
		if ( _file.exists())
			_file.delete();
	}

	// Ouverture du fichier
	public void open(@NonNull final String path, MODE mode) throws Exception
	{
		_file = new File(path);
		_mode = mode;
	}

	/***
	 * Ecrire des octets dans le fichier
	 * @param data
	 * @throws Exception
	 */
	public void write(@NonNull final byte[] data) throws Exception
	{
		if (_mode != MODE.MODE_WRITE)
			throw new IOException("Le fichier " + _file.getAbsolutePath() + " n'est pas ouvert en mode ecriture");
		OutputStream os = getOutputStream();
		if (os == null)
			throw new IOException("Fichier " + _file.getAbsolutePath() + " outputstream non initialise");

		os.write(data);
		os.close();
	}

	public void write(@NonNull final String s) throws Exception
	{
		write(s.getBytes(StandardCharsets.UTF_8));
	}

	/***
	 * Ecrire des octets dans le fichier
	 * @param input
	 * @throws Exception
	 */
	public void write(@NonNull final InputStream input) throws Exception
	{
		if (_mode != MODE.MODE_WRITE)
			throw new IOException("Le fichier " + _file.getAbsolutePath() + " n'est pas ouvert en mode ecriture");
		OutputStream os = getOutputStream();
		if (os == null)
			throw new IOException("Fichier " + _file.getAbsolutePath() + " outputstream non initialise");
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();

		int nRead;
		byte[] data = new byte[BUFFER_READ];

		while ((nRead = input.read(data, 0, data.length)) != -1)
			os.write(data, 0, nRead);

		os.close();
	}

	/***
	 * Lit entierement le fichier et le retourne dans un tableau d'octets
	 * @return
	 * @throws Exception
	 */
	public byte[] read() throws Exception
	{
		if (_mode != MODE.MODE_READ)
			throw new IOException("Le fichier " + _file.getAbsolutePath() + " n'est pas ouvert en mode lecture");

		InputStream is = getInputStream();
		if (is == null)
			throw new IOException("Fichier " + _file.getAbsolutePath() + " inputstream non initialise");

		byte[] res = readToByteArray(is);
		is.close();
		return res;
	}

	/***
	 * Fermeture du fichier
	 * @throws Exception
	 */
	public void close() throws Exception
	{
//		if ( _outputStream!=null)
//		{
//			_outputStream.flush();
//			_outputStream.close();
//		}
//
//		if( _inputStream!=null)
//		{
//			_inputStream.close();
//		}
	}


	public abstract @Nullable OutputStream getOutputStream();

	public abstract @Nullable InputStream getInputStream() ;

	/***
	 * Lit tout le contenu d'un fichier dans un tableau d'octets
	 * @param inputStream
	 * @return
	 * @throws Exception
	 */
	protected byte[] readToByteArray(@NonNull final InputStream inputStream) throws Exception
	{
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();

		int nRead;
		byte[] data = new byte[BUFFER_READ];

		while ((nRead = inputStream.read(data, 0, data.length)) != -1)
			buffer.write(data, 0, nRead);

		return buffer.toByteArray();
	}

	/***
	 * Copie le contenu de ce fichier vers le fichier donné en parametre
	 * @param output
	 * @throws Exception
	 */
	public void copyTo( @NonNull final Fichier output) throws Exception
	{
		InputStream is = getInputStream();
		OutputStream os = output.getOutputStream();

		int nRead;
		byte[] data = new byte[BUFFER_READ];

		while ((nRead = is.read(data, 0, data.length)) != -1)
			os.write(data, 0, nRead);

		is.close();
		os.flush();
		os.close();
	}
}
