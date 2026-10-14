import os
import zipfile

def zipdir(path, ziph):
    for root, dirs, files in os.walk(path):
        # Exclude .venv and weights
        if '.venv' in dirs:
            dirs.remove('.venv')
        if 'weights' in dirs:
            dirs.remove('weights')
        if '__pycache__' in dirs:
            dirs.remove('__pycache__')
            
        for file in files:
            # Skip large files or irrelevant things
            if file.endswith('.pt') or file.endswith('.mp4'):
                continue
            file_path = os.path.join(root, file)
            arcname = os.path.relpath(file_path, os.path.dirname(path))
            ziph.write(file_path, arcname)

if __name__ == '__main__':
    zip_path = r'C:\Users\Shankar\UrbanSetu\Annotx_code_only.zip'
    folder_path = r'C:\Users\Shankar\UrbanSetu\Annotx\code'
    
    with zipfile.ZipFile(zip_path, 'w', zipfile.ZIP_DEFLATED) as zipf:
        zipdir(folder_path, zipf)
    print(f"Created {zip_path}")
