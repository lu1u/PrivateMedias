package com.lpi.photosprivees;


import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.lpi.photosprivees.activities.OnActivityResultActivity;
import com.lpi.photosprivees.externalstorage.ExternalStorage;
import com.lpi.photosprivees.fichiers.FichierExterne;
import com.lpi.photosprivees.fragments.GallerieFragment;
import com.lpi.photosprivees.fragments.ImageViewFragment;
import com.lpi.photosprivees.fragments.MesFragments;
import com.lpi.photosprivees.fragments.VideoViewFragment;
import com.lpi.photosprivees.media.ListeItem;
import com.lpi.photosprivees.media.Media;
import com.lpi.photosprivees.media.PublicPrive;
import com.lpi.photosprivees.securite.EncryptionManager;
import com.lpi.photosprivees.securite.PasswordManager;
import com.lpi.photosprivees.utils.FileUtils;
import com.lpi.photosprivees.utils.MessageBoxUtils;
import com.lpi.photosprivees.utils.SuppresseurDeMedia;

import java.io.File;

public class MainActivity extends OnActivityResultActivity
{
	public static final String TAG = "PhotosPrivees";
	static final int FRAGMENT_AFFICHE_GALLERIE = 0;
	static final int FRAGMENT_AFFICHE_VIDEO = 1;
	static final int FRAGMENT_AFFICHE_IMAGE = 2;
	public static final String NOMEDIA = ".nomedia";
	private int _fragmentAffiche = -1;

	private PublicPrive _publiquePrive;
	private GallerieFragment _fragmentGallerie;
	private ImageViewFragment _fragmentImage;
	private VideoViewFragment _fragmentVideo;
	private ExternalStorage _stockageExterne;
	private EncryptionManager _encryptionManager;


	@Override
	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);

		setContentView(R.layout.activity_main);
		_publiquePrive = PublicPrive.getInstance(this);
		_fragmentGallerie = (GallerieFragment) getSupportFragmentManager().findFragmentById(R.id.frGallerie);
		_fragmentImage = (ImageViewFragment) getSupportFragmentManager().findFragmentById(R.id.frImage);
		_fragmentVideo = (VideoViewFragment) getSupportFragmentManager().findFragmentById(R.id.frVideo);
		checkAllPermissions();
		initEncryptionManager();
		initRepertoirePrive();
		initFragments();

		afficheFragment(FRAGMENT_AFFICHE_GALLERIE);


	}

	private void initEncryptionManager()
	{
		_encryptionManager = EncryptionManager.getInstance();

//		try
//		{
//			_encryptionManager = new EncryptionManager();
//		} catch (Exception e)
//		{
//			e.printStackTrace();
//			MessageBoxUtils.messageBox(this, "Erreur", "Impossible d'initialiser le gestionnaire de chiffrage", MessageBoxUtils.BOUTON_OK, null);
//		}
	}

	/***
	 * Initialisation du répertoire de stockage des medias chiffrés
	 */
	private void initRepertoirePrive()
	{
		_stockageExterne = ExternalStorage.getInstance();
		_stockageExterne.init(getString(R.string.nom_repertoire_prive));

		// Creer un fichier README pour expliquer le contenu de ce repertoire
		String nomFichierReadme = getString(R.string.readme_file);
		if (!_stockageExterne.fileExist(nomFichierReadme))
		{
			FichierExterne _fichier = _stockageExterne.createFile(nomFichierReadme);
			if (_fichier != null)
			{
				try
				{
					_fichier.write(getString(R.string.readme));
					_fichier.close();
				} catch (Exception e)
				{
					e.printStackTrace();
				}

			}
		}

		// Creer un fichier .nomedia pour eviter que les programmes de galerie photo explorent ce
		// repertoire
		if (!_stockageExterne.fileExist(NOMEDIA))
		{
			FichierExterne _fichier = _stockageExterne.createFile(NOMEDIA);
			if (_fichier != null)
			{
				try
				{
					_fichier.close();
				} catch (Exception e)
				{
					e.printStackTrace();
				}

			}
		}


//		try
//		{
//			FichierCrypte fc = _stockageExterne.creerFichierPrive("prive.txt", _encryptionManager);
//			if (fc != null)
//			{
//				fc.write("Contenu crypté");
//				fc.close();
//			}
//
//			fc = _stockageExterne.getFichierCrypte("prive.txt", _encryptionManager);
//			if (fc != null)
//			{
//				byte[] bytes = fc.read();
//				String result = new String(bytes);
//				fc.close();
//			}
//		} catch (Exception e)
//		{
//			e.printStackTrace();
//		}
	}

	private void initFragments()
	{
		_fragmentGallerie.setListener(new MesFragments.Listener()
		{
			@Override
			public void onItemClic(ListeItem item)
			{
				if (item instanceof Media)
					onAfficher((Media) item);
			}
		});
	}

	/***
	 * Selectionne un fragment a afficher
	 * @param fragmentAAfficher : une des constantes FRAGMENT_xxx
	 */
	private void afficheFragment(int fragmentAAfficher)
	{
		FragmentManager fr = getSupportFragmentManager();
		FragmentTransaction tr = fr.beginTransaction().setCustomAnimations(
				R.anim.fade_in,  // enter
				R.anim.fade_out,  // exit
				R.anim.fade_in,   // popEnter
				R.anim.fade_out  // popExit
		);

		if (fragmentAAfficher == FRAGMENT_AFFICHE_GALLERIE)
			tr.show(_fragmentGallerie);
		else tr.hide(_fragmentGallerie);

		if (fragmentAAfficher == FRAGMENT_AFFICHE_IMAGE)
			tr.show(_fragmentImage);
		else tr.hide(_fragmentImage);

		if (fragmentAAfficher == FRAGMENT_AFFICHE_VIDEO)
			tr.show(_fragmentVideo);
		else tr.hide(_fragmentVideo);

		tr.commit();

		_fragmentGallerie.onShow(fragmentAAfficher == FRAGMENT_AFFICHE_GALLERIE);
		_fragmentImage.onShow(fragmentAAfficher == FRAGMENT_AFFICHE_IMAGE);
		_fragmentVideo.onShow(fragmentAAfficher == FRAGMENT_AFFICHE_VIDEO);
		_fragmentAffiche = fragmentAAfficher;
	}

	/***
	 * Verifie que toutes les permissions necessaires sont accordees par Android
	 * Demande les permission si necessaire
	 */
	private void checkAllPermissions()
	{
		boolean allOk = true;
		for (String p : PremiereActivity.PERMISSIONS)
			if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED)
			{
				allOk = false;
				break;
			}

		if (!allOk)
			requestPermissions(PremiereActivity.PERMISSIONS, PremiereActivity.PERMISSIONS_REQUEST_CODE);
	}

	@Override
	public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
										   @NonNull int[] grantResults)
	{
		if (requestCode == PremiereActivity.PERMISSIONS_REQUEST_CODE)
			if (grantResults[0] == PackageManager.PERMISSION_GRANTED)
				initFragments();
		super.onRequestPermissionsResult(requestCode, permissions, grantResults);
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu)
	{
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.menu_main, menu);
		return true;
	}


	@Override
	public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View
			v, ContextMenu.ContextMenuInfo menuInfo)
	{
		super.onCreateContextMenu(menu, v, menuInfo);
		_fragmentGallerie.createContextMenu(getMenuInflater(), menu, v);
	}

	public void onClickTest(View v)
	{
		Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
		intent.addCategory(Intent.CATEGORY_OPENABLE);
		intent.setType("image/jpeg");
		Intent i = Intent.createChooser(intent, "Choisissez un fichier");

		launchActivityForResult(112244, i, new Listener()
		{
			@Override public void onOK(@NonNull Intent data)
			{
				Uri i = Uri.parse(data.toUri(Intent.URI_INTENT_SCHEME));
			}

			@Override public void onCancel()
			{

			}
		});
	}

	/***
	 * Choix d'un item dans le menu contextuel
	 * @param item
	 */
	@Override
	public boolean onContextItemSelected(@NonNull MenuItem item)
	{
//			launchActivityForResult(111225, new Listener()
//			{
//				@NonNull @Override public Intent getIntent()
//				{
//					Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
//					intent.addCategory(Intent.CATEGORY_OPENABLE);
//					intent.setType("image/jpeg");
//					//intent.putExtra(Intent.EXTRA_TITLE, "invoice.pdf");
//
//					return intent;
//				}
//
//				@Override public void onOK(@NonNull Intent data)
//				{
//				Uri uri = data.getData();
//				}
//
//				@Override public void onCancel()
//				{
//
//				}
//			});

		//try
		//{
		//	String path =  Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS) + File.separator + "IMG_20240811_160928.jpg";
		//	File f = new File(path);
		//	FileInputStream in = new FileInputStream(f);
		//	// Coder le fichier
		//	FichierCrypte fc = _stockageExterne.creerFichierPrive("prive.JPG", _encryptionManager);
		//	if ( fc!=null)
		//	{
		//		fc.write(in);
		//		fc.close();
		//	}
		//	in.close();
		//
		//	// Decoder le fichier
		//	fc = _stockageExterne.getFichierCrypte("prive.JPG", _encryptionManager);
		//	if ( fc!=null)
		//	{
		//		byte[] b = fc.read();
		//		fc.close();
		//		FichierExterne fe = _stockageExterne.createFile("decode.JPG");
		//		fe.write(b);
		//		fe.close();
		//	}
		//} catch (Exception e)
		//{
		//	e.printStackTrace();
		//}

		if (_fragmentGallerie.onContextItemSelected(item))
			return true;
		return super.

				onContextItemSelected(item);

	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data)
	{
		switch (requestCode)
		{
			case PublicPrive.IMAGE_REQUEST_CODE:
			{
				if (_publiquePrive.activityResult(resultCode, data))
					_fragmentGallerie.refreshListe();
			}
			break;

			case SuppresseurDeMedia.IMAGE_REQUEST_CODE:
			{
				SuppresseurDeMedia.onAndroidResult(this, resultCode);
				break;
			}
		}
		super.onActivityResult(requestCode, resultCode, data);
	}

	/***
	 * Afficher le media
	 */
	private void onAfficher(@Nullable Media media)
	{
		// Afficher le media
		if (media != null)
		{
			if (media.isPrive())
			{
				final String outputPath = getCacheDir().getAbsolutePath() + File.separator + "decrypted." +
						FileUtils.getExtension(media.getMediaPath());
				EncryptionManager.getInstance().decrypte(this, media.getMediaPath(), outputPath,
						new EncryptionManager.Listener()
						{
							@Override public void onOK()
							{
								if (media.isPhoto())
								{
									_fragmentImage.setMedia(MainActivity.this, media, outputPath);
									afficheFragment(FRAGMENT_AFFICHE_IMAGE);
								}
								else if (media.isVideo())
								{
									_fragmentVideo.setMedia(MainActivity.this, media, outputPath);
									afficheFragment(FRAGMENT_AFFICHE_VIDEO);
								}
							}

							@Override public void onError(@Nullable Exception e)
							{
								e.printStackTrace();
							}
						});
			}
			else
			{
				if (media.isPhoto())
				{
					_fragmentImage.setMedia(this, media);
					afficheFragment(FRAGMENT_AFFICHE_IMAGE);
				}
				else if (media.isVideo())
				{
					_fragmentVideo.setMedia(this, media);
					afficheFragment(FRAGMENT_AFFICHE_VIDEO);
				}
			}
		}
	}


	@Override
	protected void onPause()
	{
		PasswordManager.getInstance(this).annuleMotDePasse();
		super.onPause();
		_fragmentGallerie.videListeSiPrivees();
	}

	@Override
	public void onBackPressed()
	{
		switch (_fragmentAffiche)
		{
			case FRAGMENT_AFFICHE_VIDEO:
			case FRAGMENT_AFFICHE_IMAGE:
				//_fragmentImage.stop();
				_fragmentVideo.stop();
				afficheFragment(FRAGMENT_AFFICHE_GALLERIE);
				break;

			default:
				super.onBackPressed();
		}
	}

	public @NonNull ExternalStorage getExternalStorage()
	{
		return _stockageExterne;
	}
}