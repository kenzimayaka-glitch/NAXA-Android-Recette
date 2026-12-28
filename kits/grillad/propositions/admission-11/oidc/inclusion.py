import source,os
proof=dict(source.source(),run=int(os.environ['GITHUB_RUN_ID']),control=os.environ['GITHUB_SHA'])
print('LAB_TREE',source.digest(source.encode(proof)).upper())
print('LAB_FINISHED')
