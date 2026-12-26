package com.lpi.photosprivees;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.lpi.photosprivees.activities.OnActivityResultActivity;
import com.lpi.photosprivees.activities.SaisieMotDePasseActivity;
import com.lpi.photosprivees.externalstorage.ExternalStorage;
import com.lpi.photosprivees.securite.PasswordManager;

public class PremiereActivity extends OnActivityResultActivity
{
	static final int PERMISSIONS_REQUEST_CODE = 1143;
	@NonNull static final String[] PERMISSIONS = {
			//Manifest.permission.READ_EXTERNAL_STORAGE, // https://stackoverflow.com/questions/72948052/android-13-read-external-storage-permission-still-usable
			//Manifest.permission.WRITE_EXTERNAL_STORAGE, //https://stackoverflow.com/questions/73620790/android-13-how-to-request-write-external-storage
			Manifest.permission.ACCESS_MEDIA_LOCATION
	//Manifest.permission.MANAGE_MEDIA
};

private Button _bPermissions,_bMotDePasse,_bLancerAppli;
private TextView _tvPermissions,_tvMotDePasse,_tvConfigurationNonOk;

// DEBUG
final boolean forcePermissions=false;
final boolean forceMotDePasse=false;
final boolean forceLancerAppli=false;
private ExternalStorage _externalStorage;

@Override
protected void onCreate(Bundle savedInstanceState)
		{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_premiere);

		_bPermissions=findViewById(R.id.bPermissions);
		_tvPermissions=findViewById(R.id.tvPermissions);

		_bMotDePasse=findViewById(R.id.bMotDePasse);
		_tvMotDePasse=findViewById(R.id.tvMotDePasse);

		_bLancerAppli=findViewById(R.id.bLancer);
		_tvConfigurationNonOk=findViewById(R.id.tvMessageTermine);

		}

@Override
protected void onResume()
		{
		super.onResume();

		if(checkConfiguration())
		// Configuration deja OK, lancer directement l'activity principal
		onClickLancerApplication(_bLancerAppli);
		}

private boolean checkConfiguration()
		{
		boolean perm=checkPermissions();
		boolean mdp=checkMotDePasse();
		if((perm&&mdp)||forceLancerAppli)
		{
		_bLancerAppli.setVisibility(View.VISIBLE);
		_tvConfigurationNonOk.setVisibility(View.GONE);
		return true;
		}
		else
		{
		_bLancerAppli.setVisibility(View.GONE);
		_tvConfigurationNonOk.setVisibility(View.VISIBLE);
		return false;
		}
		}

private boolean checkMotDePasse()
		{
		if(PasswordManager.getInstance(this).configurationMotDePasseOK()&&!forceMotDePasse)
		{
		_tvMotDePasse.setVisibility(View.GONE);
		_bMotDePasse.setVisibility(View.GONE);
		return true;
		}
		else
		{
		_tvMotDePasse.setVisibility(View.VISIBLE);
		_bMotDePasse.setVisibility(View.VISIBLE);
		return false;
		}
		}

/***
 * Verifie que les permissions Android ont été accordées
 */
private boolean checkPermissions()
		{
		boolean permissions=true;
		if(forcePermissions)
		permissions=false;
		else
		for(String p:PremiereActivity.PERMISSIONS)
		if(checkSelfPermission(p)!=PackageManager.PERMISSION_GRANTED)
		{
		permissions=false;
		break;
		}

		if(permissions)
		{
		_tvPermissions.setVisibility(View.GONE);
		_bPermissions.setVisibility(View.GONE);
		}
		else
		{
		_tvPermissions.setVisibility(View.VISIBLE);
		_bPermissions.setVisibility(View.VISIBLE);
		}
		return permissions;
		}


@Override
public void onRequestPermissionsResult(int requestCode,@NonNull String[]permissions,@NonNull int[]grantResults)
		{
		if(requestCode==PremiereActivity.PERMISSIONS_REQUEST_CODE)
		checkConfiguration();

		super.onRequestPermissionsResult(requestCode,permissions,grantResults);
		}

public void onClickRepertoire(View v)
		{
//		_externalStorage = new ExternalStorage(PremiereActivity.this, "Mes medias");
//		FichierExterne _fichier = _externalStorage.createFile("readme.txt");
//		if ( _fichier!= null)
//		{
//			try
//			{
//				_fichier.write("Contenu du fichier");
//				_fichier.close();			} catch (Exception e)
//			{
//				e.printStackTrace();
//			}
//
//		}
//		MessageBoxUtils.messageBox(this, "Répertoire racine","Vous allez choisir le répertoire dans lequel seront stockés vos médias privés.\nSuggestion: créez un répertoire \"Privé\" à la racine de votre carte d'extension. Les fichiers stockés dans ce répertoire seront cryptés et ne seront pas lisible par les autres applications",
//				 MessageBoxUtils.BOUTON_OK | MessageBoxUtils.BOUTON_CANCEL, new MessageBoxUtils.Listener()
//				{
//					@Override public void onOk()
//					{
//						createFolderOnSD("Private", new Listener()
//						{
//							@Override public void onOK(@NonNull Uri uri)
//							{
//								//baseDocumentTreeUri = Objects.requireNonNull(data).getData();
//								//
//								//// take persistable Uri Permission for future use
//								getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
//								//SharedPreferences preferences = getSharedPreferences("com.example.geofriend.fileutility", MODE_PRIVATE);
//								//preferences.edit().putString("filestorageuri", data.getData().toString()).apply();
//								Preferences preferences = Preferences.getInstance(PremiereActivity.this);
//								preferences.setString(Preferences.PREFERENCES_REPERTOIRE_RACINE, uri.toString());
//
//								// Tenter de créer un fichier dans ce repertoire
//								try
//								{
//									FichierExterne fichier = FichierExterne.create(PremiereActivity.this, uri, "test.txt");
//									fichier.write("contenu!");
//									fichier.close();
//								} catch (Exception e)
//								{
//									e.printStackTrace();
//								}
//
//								onResume();
//							}
//
//							@Override public void onCancel()
//							{
//
//							}
//						});
//					}
//
//					@Override public void onCancel()
//					{
//
//					}
//				});

		}

public void onClickAccorderPermissions(View v)
		{
			if (Build.VERSION.SDK_INT >= 30)
			{
				if (!Environment.isExternalStorageManager())
				{
					Intent getpermission = new Intent();
					getpermission.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
					startActivity(getpermission);
				}
			}
		requestPermissions(PremiereActivity.PERMISSIONS,PremiereActivity.PERMISSIONS_REQUEST_CODE);
		}

public void onClickMotDePasse(View v)
		{
		SaisieMotDePasseActivity.saisieMotDePasse(this,new SaisieMotDePasseActivity.Listener()
		{
@Override
public void onOK()
		{
		checkConfiguration();
		}

@Override
public void onCancel()
		{
		}
		});
		}

public void onClickLancerApplication(View v)
		{
		Intent intent=new Intent(this, MainActivity.class);
		intent.setFlags(intent.getFlags()|Intent.FLAG_ACTIVITY_CLEAR_TASK/*|Intent.FLAG_ACTIVITY_NO_HISTORY*/);
		startActivity(intent);
		}
		}